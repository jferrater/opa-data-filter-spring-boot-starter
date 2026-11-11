package com.github.jferrater.opadatafiltermongospringbootstarter.query;

import opa.datafilter.core.ast.db.query.PredicateConverter;
import opa.datafilter.core.ast.db.query.elements.SqlPredicate;
import opa.datafilter.core.ast.db.query.exception.PartialEvaluationException;
import opa.datafilter.core.ast.db.query.model.response.OpaCompilerResponse;
import opa.datafilter.core.ast.db.query.model.response.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.List;
import java.util.Objects;

import static java.util.stream.Collectors.toList;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

/**
 * Translates OPA compiler AST response into Spring Data MongoDB {@link Query} and {@link Criteria}.
 * Handles nested document dot-notation, not-equal operators, and unconditional evaluation.
 *
 * @author joffryferrater
 */
public class AstToMongoDBQuery {

    private static final Logger LOGGER = LoggerFactory.getLogger(AstToMongoDBQuery.class);

    private final OpaCompilerResponse opaCompilerResponse;

    public AstToMongoDBQuery(OpaCompilerResponse opaCompilerResponse) {
        this.opaCompilerResponse = opaCompilerResponse;
    }

    public Query createQuery() {
        if (opaCompilerResponse == null || opaCompilerResponse.getResult() == null || opaCompilerResponse.getResult().getQueries() == null) {
            throw new PartialEvaluationException("The Open Policy Agent partial evaluation has returned an empty result");
        }
        List<List<Predicate>> predicates = opaCompilerResponse.getResult().getQueries();
        if (predicates.isEmpty()) {
            throw new PartialEvaluationException("The Open Policy Agent partial evaluation has returned an empty result");
        }

        // If any branch in DNF is unconditionally true ([]), the entire query evaluates to unconstrained permit
        if (predicates.stream().anyMatch(q -> q == null || q.isEmpty())) {
            return new Query();
        }

        List<Criteria> criteriaList = predicates.stream()
                .map(this::chainCriteriaByAndOperator)
                .collect(toList());
        Criteria chainedCriterias = chainCriteriaByOrOperator(criteriaList);
        return query(chainedCriterias);
    }

    Criteria chainCriteriaByOrOperator(List<Criteria> criteriaList) {
        Criteria[] criteriaArray = criteriaList.stream()
                .filter(Objects::nonNull)
                .toArray(Criteria[]::new);
        if (criteriaArray.length == 0) {
            throw new PartialEvaluationException("The Open Policy Agent partial evaluation has returned an empty result");
        } else if (criteriaArray.length == 1) {
            return criteriaArray[0];
        } else {
            Criteria criteria = new Criteria();
            criteria.orOperator(criteriaArray);
            return criteria;
        }
    }

    Criteria chainCriteriaByAndOperator(List<Predicate> predicates) {
        List<SqlPredicate> sqlPredicates = predicates.stream()
                .map(predicate -> new PredicateConverter(predicate).astToSqlPredicate())
                .filter(Objects::nonNull)
                .collect(toList());
        if (sqlPredicates.isEmpty()) {
            return new Criteria();
        }

        Criteria whereCriteria = initialCriteria(sqlPredicates.get(0));
        for (int x = 1; x < sqlPredicates.size(); x++) {
            whereCriteria = andCriteria(sqlPredicates.get(x), whereCriteria);
        }
        return whereCriteria;
    }

    Criteria initialCriteria(SqlPredicate sqlPredicate) {
        String attributeName = getAttributeName(sqlPredicate);
        Criteria criteria = where(attributeName);
        return createComparisonCriteria(sqlPredicate, criteria);
    }

    Criteria andCriteria(SqlPredicate sqlPredicate, Criteria whereCriteria) {
        String attributeName = getAttributeName(sqlPredicate);
        Criteria criteria = whereCriteria.and(attributeName);
        return createComparisonCriteria(sqlPredicate, criteria);
    }

    /**
     * Extracts MongoDB attribute path by stripping collection prefix (e.g. "pets.owner" -> "owner",
     * "pets.address.city" -> "address.city", "owner" -> "owner").
     */
    private String getAttributeName(SqlPredicate sqlPredicate) {
        String leftExpression = sqlPredicate.getLeftExpression();
        if (leftExpression == null || leftExpression.isBlank()) {
            return "";
        }
        int firstDot = leftExpression.indexOf('.');
        if (firstDot >= 0 && firstDot < leftExpression.length() - 1) {
            return leftExpression.substring(firstDot + 1);
        }
        return leftExpression;
    }

    private Criteria createComparisonCriteria(SqlPredicate sqlPredicate, Criteria criteria) {
        String operator = sqlPredicate.getOperator();
        Object rightExpression = sqlPredicate.getRightExpression();
        switch (operator) {
            case "=":
                return criteria.is(rightExpression);
            case "<>":
            case "!=":
                return criteria.ne(rightExpression);
            case "<":
                return criteria.lt(rightExpression);
            case "<=":
                return criteria.lte(rightExpression);
            case ">":
                return criteria.gt(rightExpression);
            case ">=":
                return criteria.gte(rightExpression);
            default:
                LOGGER.warn("MongoDB criteria equivalent of SQL operator '{}' is not supported", operator);
                return criteria;
        }
    }
}
