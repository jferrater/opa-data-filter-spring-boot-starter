package com.github.jferrater.opadatafiltermongospringbootstarter.query;

import opa.datafilter.core.ast.db.query.elements.SqlPredicate;
import opa.datafilter.core.ast.db.query.exception.PartialEvauationException;
import opa.datafilter.core.ast.db.query.model.response.OpaCompilerResponse;
import opa.datafilter.core.ast.db.query.model.response.Predicate;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import static com.github.jferrater.opadatafiltermongospringbootstarter.TestBase.opaCompilerResponse;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author joffryferrater
 */
class AstToMongoDBQueryTest {

    private AstToMongoDBQuery target;

    private static OpaCompilerResponse opaCompilerResponse;

    @DisplayName("Given a sample Open Policy Agent compiler API response")
    @BeforeAll
    static void init() throws IOException {
        opaCompilerResponse = opaCompilerResponse();
    }

    @BeforeEach
    void setUp() {
        target = new AstToMongoDBQuery(opaCompilerResponse);
    }

    @Test
    void shouldConvertSqlPredicateEqualOperatorToMongoDbCriteria() {
        SqlPredicate sqlPredicate1 = new SqlPredicate("pets.owner", "=", "alice");

        Criteria result = target.initialCriteria(sqlPredicate1);
        String resultInString = result.getCriteriaObject().toJson();

        assertThat(resultInString, is("{\"owner\": \"alice\"}"));
    }

    @Test
    void shouldConvertSqlPredicateLessThanOperatorToMongoDbCriteria() {
        SqlPredicate sqlPredicate1 = new SqlPredicate("pets.owner", "<", 3);

        Criteria result = target.initialCriteria(sqlPredicate1);
        String resultInString = result.getCriteriaObject().toJson();

        assertThat(resultInString, is("{\"owner\": {\"$lt\": 3}}"));
    }

    @Test
    void shouldConvertSqlPredicateLessThanOrEqualToOperatorToMongoDbCriteria() {
        SqlPredicate sqlPredicate1 = new SqlPredicate("pets.owner", "<=", 5.14);

        Criteria result = target.initialCriteria(sqlPredicate1);
        String resultInString = result.getCriteriaObject().toJson();

        assertThat(resultInString, is("{\"owner\": {\"$lte\": 5.14}}"));
    }

    @Test
    void shouldConvertSqlPredicateGreaterThanOperatorToMongoDbCriteria() {
        SqlPredicate sqlPredicate1 = new SqlPredicate("pets.owner", ">", 4L);

        Criteria result = target.initialCriteria(sqlPredicate1);
        String resultInString = result.getCriteriaObject().toJson();

        assertThat(resultInString, is("{\"owner\": {\"$gt\": 4}}"));
    }

    @Test
    void shouldConvertSqlPredicateGreaterThanOrEqualToOperatorToMongoDbCriteria() {
        SqlPredicate sqlPredicate1 = new SqlPredicate("pets.owner", ">=", 4);

        Criteria result = target.initialCriteria(sqlPredicate1);
        String resultInString = result.getCriteriaObject().toJson();

        assertThat(resultInString, is("{\"owner\": {\"$gte\": 4}}"));
    }

    @Test
    void shouldNotChainToOrOperatorForSingleCriteria() {
        SqlPredicate sqlPredicate1 = new SqlPredicate("pets.owner", ">", 4.4263463);
        Criteria criteria = target.initialCriteria(sqlPredicate1);

        Criteria result = target.chainCriteriaByOrOperator(List.of(criteria));
        String resultInString = result.getCriteriaObject().toJson();

        assertThat(resultInString, is("{\"owner\": {\"$gt\": 4.4263463}}"));
    }

    @Test
    void shouldThrowPartialEvaluationException() {
        assertThrows(PartialEvauationException.class, () -> target.chainCriteriaByOrOperator(Collections.emptyList()));
    }

    @Test
    void shouldChainCriteriaByAndOperationCriteria() {
        List<Predicate> predicates = opaCompilerResponse.getResult().getQueries().get(0);

        Criteria result = target.chainCriteriaByAndOperator(predicates);
        String resultInString = result.getCriteriaObject().toJson();

        assertThat(resultInString, is("{\"owner\": \"alice\", \"name\": \"fluffy\"}"));
    }

    @Test
    void shouldCreateMongoDBQuery() {
        Query query = target.createQuery();

        assertThat(query, is(notNullValue()));

        String result = query.getQueryObject().toJson();
        assertThat(result, is("{\"$or\": [{\"owner\": \"alice\", \"name\": \"fluffy\"}, {\"veterinarian\": \"alice\", \"clinic\": \"SOMA\", \"name\": \"fluffy\"}]}"));
    }

    @Test
    void shouldConvertNotEqualOperatorToMongoDbCriteria() {
        SqlPredicate sqlPredicate = new SqlPredicate("pets.owner", "<>", "bob");
        Criteria criteria = target.initialCriteria(sqlPredicate);
        assertThat(criteria.getCriteriaObject().toJson(), is("{\"owner\": {\"$ne\": \"bob\"}}"));
    }

    @Test
    void shouldHandleNestedDocumentPath() {
        SqlPredicate sqlPredicate = new SqlPredicate("pets.address.city", "=", "Stockholm");
        Criteria criteria = target.initialCriteria(sqlPredicate);
        assertThat(criteria.getCriteriaObject().toJson(), is("{\"address.city\": \"Stockholm\"}"));
    }

    @Test
    void shouldHandleUnconditionalTrueResponse() {
        OpaCompilerResponse trueResponse = new OpaCompilerResponse();
        opa.datafilter.core.ast.db.query.model.response.Result trueResult = new opa.datafilter.core.ast.db.query.model.response.Result();
        trueResult.setQueries(List.of(List.of())); // queries: [[]]
        trueResponse.setResult(trueResult);

        AstToMongoDBQuery queryBuilder = new AstToMongoDBQuery(trueResponse);
        Query query = queryBuilder.createQuery();
        assertThat(query.getQueryObject().toJson(), is("{}"));
    }

    @Test
    void shouldThrowPartialEvaluationExceptionOnEmptyQueries() {
        OpaCompilerResponse emptyResponse = new OpaCompilerResponse();
        opa.datafilter.core.ast.db.query.model.response.Result emptyResult = new opa.datafilter.core.ast.db.query.model.response.Result();
        emptyResult.setQueries(List.of());
        emptyResponse.setResult(emptyResult);

        AstToMongoDBQuery queryBuilder = new AstToMongoDBQuery(emptyResponse);
        assertThrows(PartialEvauationException.class, queryBuilder::createQuery);
    }
}