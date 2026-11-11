package opa.datafilter.core.ast.db.query.sql;

import opa.datafilter.core.ast.db.query.TestBase;
import opa.datafilter.core.ast.db.query.exception.PartialEvaluationException;
import opa.datafilter.core.ast.db.query.exception.PartialEvauationException;
import opa.datafilter.core.ast.db.query.model.request.PartialRequest;
import opa.datafilter.core.ast.db.query.model.response.OpaCompilerResponse;
import opa.datafilter.core.ast.db.query.model.response.Predicate;
import opa.datafilter.core.ast.db.query.model.response.Result;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author joffryferrater
 */
class AstToSqlTest extends TestBase {

    private AstToSql target;
    private static OpaCompilerResponse opaCompilerResponse;
    private PartialRequest partialRequest;

    @DisplayName("Given a sample Open Policy Agent compiler API response")
    @BeforeAll
    static void init() throws IOException {
        opaCompilerResponse = opaCompilerResponse();
    }

    @BeforeEach
    void setUp() {
        partialRequest = PartialRequest.builder()
                .unknowns(Set.of("data.pets")).build();
        target = new AstToSql(opaCompilerResponse);
    }

    @Test
    void shouldGetConstraintsFromPredicates() {
        List<Predicate> predicates = opaCompilerResponse.getResult().getQueries().get(0);

        String result = target.andOperationConstraints(predicates);

        assertThat(result, is("(pets.owner = 'alice' AND pets.name = 'fluffy')"));
    }

    @Test
    void shouldGetSqlQueryStatementsFromPartialRequests() {
        String result = target.getSqlQueryStatements(partialRequest);
        assertThat(result, is("SELECT * FROM pets WHERE (pets.owner = 'alice' AND pets.name = 'fluffy') OR (pets.veterinarian = 'alice' AND pets.clinic = 'SOMA' AND pets.name = 'fluffy');"));
    }

    @Test
    void shouldGetSqlQueryStatementsFromUnknowns() {
        String result = target.getSqlQueryStatements(Set.of("data.pets"));
        assertThat(result, is("SELECT * FROM pets WHERE (pets.owner = 'alice' AND pets.name = 'fluffy') OR (pets.veterinarian = 'alice' AND pets.clinic = 'SOMA' AND pets.name = 'fluffy');"));
    }

    @Test
    void shouldHandleUnconditionalTrueResponse() {
        // In OPA Compile API: queries: [[]] represents unconditional true (all records allowed)
        OpaCompilerResponse trueResponse = new OpaCompilerResponse();
        Result trueResult = new Result();
        List<List<Predicate>> queries = new ArrayList<>();
        queries.add(Collections.emptyList());
        trueResult.setQueries(queries);
        trueResponse.setResult(trueResult);

        AstToSql unconditionalTarget = new AstToSql(trueResponse);
        String sql = unconditionalTarget.getSqlQueryStatements(partialRequest);
        assertThat(sql, is("SELECT * FROM pets;"));
    }

    @Test
    void shouldHandleDisjunctionWithUnconditionalTrueBranch() {
        // When one branch in DNF is empty ([] OR [conditions]), the whole expression is TRUE
        OpaCompilerResponse disjunctionResponse = new OpaCompilerResponse();
        Result result = new Result();
        List<List<Predicate>> queries = new ArrayList<>();
        queries.add(Collections.emptyList());
        queries.add(opaCompilerResponse.getResult().getQueries().get(0));
        result.setQueries(queries);
        disjunctionResponse.setResult(result);

        AstToSql disjunctionTarget = new AstToSql(disjunctionResponse);
        String sql = disjunctionTarget.getSqlQueryStatements(partialRequest);
        assertThat(sql, is("SELECT * FROM pets;"));
    }

    @Test
    void shouldThrowPartialEvaluationExceptionOnEmptyQueries() {
        OpaCompilerResponse emptyResponse = new OpaCompilerResponse();
        Result emptyResult = new Result();
        emptyResult.setQueries(Collections.emptyList());
        emptyResponse.setResult(emptyResult);

        AstToSql emptyTarget = new AstToSql(emptyResponse);
        assertThrows(PartialEvaluationException.class, () -> emptyTarget.getSqlQueryStatements(partialRequest));
    }

    @Test
    void shouldThrowPartialEvaluationExceptionOnNullResponse() {
        AstToSql nullTarget = new AstToSql(null);
        assertThrows(PartialEvaluationException.class, () -> nullTarget.getSqlQueryStatements(partialRequest));
    }
}
