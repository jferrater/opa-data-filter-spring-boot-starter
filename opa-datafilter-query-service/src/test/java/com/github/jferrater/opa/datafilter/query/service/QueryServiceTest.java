package com.github.jferrater.opa.datafilter.query.service;

import com.github.jferrater.opa.datafilter.query.service.model.PartialRequest;
import com.github.jferrater.opa.datafilter.query.service.model.QueryResponse;
import com.github.jferrater.opadatafiltermongospringbootstarter.query.MongoQueryService;
import opa.datafilter.core.ast.db.query.service.OpaClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.query.BasicQuery;

import java.util.Map;
import java.util.Set;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * @author joffryferrater
 */
@ExtendWith(MockitoExtension.class)
class QueryServiceTest {

    private QueryService target;

    @Mock
    private OpaClientService opaClientService;
    @Mock
    @SuppressWarnings("rawtypes")
    private MongoQueryService mongoQueryService;

    @BeforeEach
    void setUp() {
        target = new QueryService(opaClientService, mongoQueryService);
    }

    @Test
    void shouldReturnSqlQuery() {
        when(opaClientService.getExecutableSqlStatements(any(opa.datafilter.core.ast.db.query.model.request.PartialRequest.class)))
                .thenReturn("SELECT * FROM pets WHERE pets.name = 'fluffy';");

        PartialRequest request = new PartialRequest("data.pets.allow", Map.of(), Set.of("data.pets"));
        QueryResponse result = target.getSqlQuery(request);

        assertThat(result, is(notNullValue()));
        assertThat(result.getResult(), is("SELECT * FROM pets WHERE pets.name = 'fluffy';"));
    }

    @Test
    void shouldReturnMongoDbQuery() {
        BasicQuery query = new BasicQuery("{ age : { $lt : 50 }, balance : { $gt : 1000.00 }}");
        when(mongoQueryService.getMongoDBQuery(any(opa.datafilter.core.ast.db.query.model.request.PartialRequest.class)))
                .thenReturn(query);

        PartialRequest request = new PartialRequest("data.pets.allow", Map.of(), Set.of("data.pets"));
        QueryResponse result = target.getMongoDbQuery(request);

        assertThat(result, is(notNullValue()));
        assertThat(result.getResult(), is(query.getQueryObject().toJson()));
    }

    @Test
    void shouldThrowIllegalArgumentExceptionOnNullRequest() {
        assertThrows(IllegalArgumentException.class, () -> target.getSqlQuery(null));
        assertThrows(IllegalArgumentException.class, () -> target.getMongoDbQuery(null));
    }
}
