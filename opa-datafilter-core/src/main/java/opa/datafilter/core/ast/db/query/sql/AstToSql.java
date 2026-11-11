package opa.datafilter.core.ast.db.query.sql;

import opa.datafilter.core.ast.db.query.PredicateConverter;
import opa.datafilter.core.ast.db.query.elements.LogicalOperation;
import opa.datafilter.core.ast.db.query.elements.SqlPredicate;
import opa.datafilter.core.ast.db.query.exception.PartialEvaluationException;
import opa.datafilter.core.ast.db.query.model.request.PartialRequest;
import opa.datafilter.core.ast.db.query.model.response.OpaCompilerResponse;
import opa.datafilter.core.ast.db.query.model.response.Predicate;
import opa.datafilter.core.ast.db.query.util.SqlUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static java.util.stream.Collectors.toList;

/**
 * Translates an OPA compiler response into an executable SQL query.
 *
 * @author joffryferrater
 */
public class AstToSql {

    private final OpaCompilerResponse opaCompilerResponse;

    public AstToSql(OpaCompilerResponse opaCompilerResponse) {
        this.opaCompilerResponse = opaCompilerResponse;
    }

    public String getSqlQueryStatements(PartialRequest partialRequest) {
        if (partialRequest == null || partialRequest.getUnknowns() == null) {
            return sqlQueries(List.of("*"));
        }
        List<String> unknowns = new ArrayList<>(partialRequest.getUnknowns());
        return sqlQueries(unknowns);
    }

    public String getSqlQueryStatements(Set<String> opaPartialRequestUnknownProperty) {
        if (opaPartialRequestUnknownProperty == null || opaPartialRequestUnknownProperty.isEmpty()) {
            return sqlQueries(List.of("*"));
        }
        List<String> unknowns = new ArrayList<>(opaPartialRequestUnknownProperty);
        return sqlQueries(unknowns);
    }

    private String sqlQueries(List<String> unknowns) {
        List<String> tableNames = unknowns.stream()
                .map(SqlUtil::getTableName)
                .collect(toList());

        SqlStatement sqlStatement = new SqlStatement.Builder()
                .select("*")
                .from(tableNames.isEmpty() ? List.of("*") : tableNames)
                .where(whereClauseConstraints())
                .build();
        return sqlStatement.getExecutableSqlStatements();
    }

    private String whereClauseConstraints() {
        if (opaCompilerResponse == null || opaCompilerResponse.getResult() == null || opaCompilerResponse.getResult().getQueries() == null) {
            throw new PartialEvaluationException("The Open Policy Agent partial evaluation has returned an empty result");
        }
        List<List<Predicate>> queries = opaCompilerResponse.getResult().getQueries();
        if (queries.isEmpty()) {
            throw new PartialEvaluationException("The Open Policy Agent partial evaluation has returned an empty result");
        }

        // If any branch in the DNF disjunction is unconditionally true (empty list of predicates),
        // the entire disjunction evaluates to true, requiring no WHERE clause.
        boolean isUnconditionallyTrue = queries.stream().anyMatch(q -> q == null || q.isEmpty());
        if (isUnconditionallyTrue) {
            return "";
        }

        List<String> predicatesInString = queries.stream()
                .map(this::andOperationConstraints)
                .filter(Objects::nonNull)
                .filter(s -> !s.isBlank())
                .collect(toList());

        if (predicatesInString.isEmpty()) {
            return "";
        }

        String concatByOrOperation = SqlUtil.concat(predicatesInString, " " + LogicalOperation.OR.name() + " ");
        return concatByOrOperation == null ? "" : concatByOrOperation;
    }

    String andOperationConstraints(List<Predicate> predicates) {
        if (predicates == null || predicates.isEmpty()) {
            return null;
        }
        List<SqlPredicate> sqlPredicates = predicates.stream()
                .map(predicate -> new PredicateConverter(predicate).astToSqlPredicate())
                .filter(Objects::nonNull)
                .collect(toList());
        return SqlUtil.concatByAndOperation(sqlPredicates);
    }
}
