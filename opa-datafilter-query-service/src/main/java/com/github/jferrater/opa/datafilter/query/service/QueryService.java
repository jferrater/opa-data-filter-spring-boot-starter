package com.github.jferrater.opa.datafilter.query.service;

import com.github.jferrater.opa.datafilter.query.service.model.PartialRequest;
import com.github.jferrater.opa.datafilter.query.service.model.QueryResponse;
import com.github.jferrater.opadatafiltermongospringbootstarter.query.MongoQueryService;
import opa.datafilter.core.ast.db.query.service.OpaClientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Service orchestrating OPA partial request translation into SQL and MongoDB queries.
 *
 * @author joffryferrater
 */
@Service
public class QueryService {

    private static final Logger LOGGER = LoggerFactory.getLogger(QueryService.class);

    private final OpaClientService opaClientService;
    @SuppressWarnings("rawtypes")
    private final MongoQueryService mongoQueryService;

    @SuppressWarnings("rawtypes")
    public QueryService(OpaClientService opaClientService, MongoQueryService mongoQueryService) {
        this.opaClientService = opaClientService;
        this.mongoQueryService = mongoQueryService;
    }

    public QueryResponse getSqlQuery(PartialRequest partialRequest) {
        if (partialRequest == null) {
            throw new IllegalArgumentException("PartialRequest must not be null");
        }
        LOGGER.info("Translating partial request to SQL query");
        opa.datafilter.core.ast.db.query.model.request.PartialRequest coreRequest = convertToOpaPartialRequest(partialRequest);
        String sqlStatements = opaClientService.getExecutableSqlStatements(coreRequest);
        return new QueryResponse(sqlStatements, Collections.emptyList());
    }

    public QueryResponse getMongoDbQuery(PartialRequest partialRequest) {
        if (partialRequest == null) {
            throw new IllegalArgumentException("PartialRequest must not be null");
        }
        LOGGER.info("Translating partial request to MongoDB query");
        opa.datafilter.core.ast.db.query.model.request.PartialRequest coreRequest = convertToOpaPartialRequest(partialRequest);
        Query mongoDBQuery = mongoQueryService.getMongoDBQuery(coreRequest);
        return new QueryResponse(mongoDBQuery.getQueryObject().toJson(), Collections.emptyList());
    }

    private opa.datafilter.core.ast.db.query.model.request.PartialRequest convertToOpaPartialRequest(PartialRequest partialRequest) {
        return new opa.datafilter.core.ast.db.query.model.request.PartialRequest(
                partialRequest.getQuery(),
                partialRequest.getInput(),
                partialRequest.getUnknowns()
        );
    }
}
