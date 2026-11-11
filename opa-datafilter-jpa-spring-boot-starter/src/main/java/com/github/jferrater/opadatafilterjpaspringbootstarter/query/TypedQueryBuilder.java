package com.github.jferrater.opadatafilterjpaspringbootstarter.query;

import opa.datafilter.core.ast.db.query.PredicateConverter;
import opa.datafilter.core.ast.db.query.elements.SqlPredicate;
import opa.datafilter.core.ast.db.query.exception.PartialEvaluationException;
import opa.datafilter.core.ast.db.query.model.response.OpaCompilerResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.util.Assert;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.List;
import java.util.Objects;

import static java.util.stream.Collectors.toList;
import static org.springframework.data.jpa.repository.query.QueryUtils.toOrders;

/**
 * Builds JPA {@link TypedQuery} from OPA compiler response AST.
 * Handles nested attribute paths, operand inversions, relational operators, and unconditional evaluation.
 *
 * @author joffryferrater
 *
 * @param <T> The domain entity type
 */
public class TypedQueryBuilder<T> {

    private static final Logger LOGGER = LoggerFactory.getLogger(TypedQueryBuilder.class);

    private final OpaCompilerResponse opaCompilerResponse;
    private final EntityManager entityManager;

    public TypedQueryBuilder(OpaCompilerResponse opaCompilerResponse, EntityManager entityManager) {
        this.opaCompilerResponse = opaCompilerResponse;
        this.entityManager = entityManager;
    }

    public <S extends T> TypedQuery<S> getTypedQuery(Class<S> domainClass, Sort sort) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<S> criteriaQuery = criteriaBuilder.createQuery(domainClass);

        Root<S> root = applyPredicates(domainClass, criteriaQuery);
        criteriaQuery.select(root);
        if (sort.isSorted()) {
            criteriaQuery.orderBy(toOrders(sort, root, criteriaBuilder));
        }
        return entityManager.createQuery(criteriaQuery);
    }

    private <U extends T> Root<U> applyPredicates(Class<U> domainClass, CriteriaQuery<U> criteriaQuery) {
        Assert.notNull(domainClass, "Domain class must not be null!");
        Assert.notNull(criteriaQuery, "CriteriaQuery must not be null!");

        Root<U> root = criteriaQuery.from(domainClass);
        if (isUnconditionallyTrue()) {
            return root;
        }

        Predicate predicate = orPredicates(root);
        if (predicate == null) {
            throw new PartialEvaluationException("The OPA partial evaluation returns empty result. User may not have permissions!");
        }
        criteriaQuery.where(predicate);
        return root;
    }

    private boolean isUnconditionallyTrue() {
        if (opaCompilerResponse == null || opaCompilerResponse.getResult() == null || opaCompilerResponse.getResult().getQueries() == null) {
            return false;
        }
        List<List<opa.datafilter.core.ast.db.query.model.response.Predicate>> queries = opaCompilerResponse.getResult().getQueries();
        return !queries.isEmpty() && queries.stream().anyMatch(q -> q == null || q.isEmpty());
    }

    <S extends T> Predicate orPredicates(Root<S> root) {
        if (opaCompilerResponse == null || opaCompilerResponse.getResult() == null || opaCompilerResponse.getResult().getQueries() == null) {
            return null;
        }
        List<List<opa.datafilter.core.ast.db.query.model.response.Predicate>> opaPredicates = opaCompilerResponse.getResult().getQueries();
        if (opaPredicates.isEmpty()) {
            return null;
        }
        Predicate[] predicates = opaPredicates.stream()
                .map(opaPredicateObjList -> andPredicates(opaPredicateObjList, root))
                .filter(Objects::nonNull)
                .collect(toList()).toArray(Predicate[]::new);
        if (predicates.length == 0) {
            return null;
        }
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        return criteriaBuilder.or(predicates);
    }

    <S extends T> Predicate andPredicates(List<opa.datafilter.core.ast.db.query.model.response.Predicate> opaPredicateObjList, Root<S> root) {
        List<Predicate> predicates = getPredicatesFromOpaResponse(opaPredicateObjList, root);
        if (predicates.isEmpty()) {
            return null;
        }
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
    }

    <U extends T> List<Predicate> getPredicatesFromOpaResponse(
            List<opa.datafilter.core.ast.db.query.model.response.Predicate> opaPredicateObjList,
            Root<U> root) {
        return opaPredicateObjList.stream()
                .map(opaPredicate -> new PredicateConverter(opaPredicate).astToSqlPredicate())
                .filter(Objects::nonNull)
                .map(sqlPredicate -> createPredicate(sqlPredicate, root))
                .filter(Objects::nonNull)
                .collect(toList());
    }

    <U extends T> Predicate createPredicate(SqlPredicate sqlPredicate, Root<U> root) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        String operator = sqlPredicate.getOperator();
        String leftExpression = sqlPredicate.getLeftExpression();
        Path<?> path = getPath(root, leftExpression);
        Object rightExpression = sqlPredicate.getRightExpression();

        if (rightExpression == null) {
            if ("=".equals(operator)) {
                return criteriaBuilder.isNull(path);
            } else if ("<>".equals(operator) || "!=".equals(operator)) {
                return criteriaBuilder.isNotNull(path);
            }
        }

        switch (operator) {
            case "=":
                return criteriaBuilder.equal(path, rightExpression);
            case "<>":
            case "!=":
                return criteriaBuilder.notEqual(path, rightExpression);
            case "<":
            case "<=":
            case ">":
            case ">=":
                return createComparisonPredicate(operator, path, rightExpression);
            default:
                LOGGER.warn("Criteria equivalent of SQL operator '{}' is not supported", operator);
                return null;
        }
    }

    /**
     * Resolves dot-notated attribute paths on the entity Root, supporting nested entities or embedded fields.
     */
    private <U extends T> Path<?> getPath(Root<U> root, String leftExpression) {
        if (leftExpression == null || leftExpression.isBlank()) {
            throw new IllegalArgumentException("Left expression in predicate cannot be null or empty");
        }
        String[] segments = leftExpression.split("\\.");
        int startIndex = (segments.length > 1) ? 1 : 0;
        Path<?> path = root.get(segments[startIndex]);
        for (int i = startIndex + 1; i < segments.length; i++) {
            path = path.get(segments[i]);
        }
        return path;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private Predicate createComparisonPredicate(String operator, Path<?> path, Object rightExpression) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        if (rightExpression instanceof Comparable) {
            Comparable comp = (Comparable) rightExpression;
            Expression<Comparable> compPath = (Expression<Comparable>) (Expression<?>) path;
            switch (operator) {
                case "<":
                    return cb.lessThan(compPath, comp);
                case "<=":
                    return cb.lessThanOrEqualTo(compPath, comp);
                case ">":
                    return cb.greaterThan(compPath, comp);
                case ">=":
                    return cb.greaterThanOrEqualTo(compPath, comp);
                default:
                    return null;
            }
        }
        LOGGER.warn("Operator '{}' not supported for non-comparable expression: {}", operator, rightExpression);
        return null;
    }
}
