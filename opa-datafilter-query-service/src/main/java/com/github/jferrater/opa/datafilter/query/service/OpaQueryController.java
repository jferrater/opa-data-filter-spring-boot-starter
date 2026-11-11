package com.github.jferrater.opa.datafilter.query.service;

import com.github.jferrater.opa.datafilter.query.service.model.ApiError;
import com.github.jferrater.opa.datafilter.query.service.model.PartialRequest;
import com.github.jferrater.opa.datafilter.query.service.model.QueryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Controller exposing REST API for translating OPA partial evaluation requests into SQL or MongoDB queries.
 *
 * @author joffryferrater
 */
@RestController
@Tag(name = "query_service", description = "The OPA Data Filter Query API")
public class OpaQueryController {

    private final QueryService queryService;

    public OpaQueryController(QueryService queryService) {
        this.queryService = queryService;
    }

    @Operation(
            summary = "Translates OPA partial request into a SQL or MongoDB query",
            description = "Returns a native SQL or MongoDB query translated from the supplied OPA partial request without executing it.",
            tags = "query_service"
    )
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Query successfully translated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = QueryResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Bad Request - invalid query type or malformed partial request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = QueryResponse.class))),
                    @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = QueryResponse.class)))
            }
    )
    @PostMapping(value = "/query", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<QueryResponse> getQueryStatement(
            @Parameter(description = "Target database query dialect: 'sql' or 'mongodb'", example = "sql")
            @RequestParam("type") String type,
            @Valid @RequestBody PartialRequest partialRequest) {

        if (type == null) {
            return badRequest("Query type parameter is required. Valid values: 'sql', 'mongodb'");
        }

        String normalizedType = type.trim().toLowerCase();
        if ("sql".equals(normalizedType)) {
            QueryResponse queryResponse = queryService.getSqlQuery(partialRequest);
            return ResponseEntity.ok(queryResponse);
        } else if ("mongodb".equals(normalizedType) || "mongo".equals(normalizedType)) {
            QueryResponse queryResponse = queryService.getMongoDbQuery(partialRequest);
            return ResponseEntity.ok(queryResponse);
        }

        return badRequest("Unsupported query type '" + type + "'. Supported types are: 'sql', 'mongodb'");
    }

    private ResponseEntity<QueryResponse> badRequest(String message) {
        ApiError apiError = new ApiError(HttpStatus.BAD_REQUEST.value(), message);
        QueryResponse response = new QueryResponse(null, List.of(apiError));
        return ResponseEntity.badRequest().body(response);
    }
}
