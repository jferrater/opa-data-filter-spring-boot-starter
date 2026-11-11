package com.github.jferrater.opa.datafilter.query.service.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author joffryferrater
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Schema
public class QueryResponse {

    @JsonProperty("result")
    private Object result;
    @JsonProperty("errors")
    private List<ApiError> errors = new ArrayList<>();

    public QueryResponse() {
    }

    public QueryResponse(Object result, List<ApiError> errors) {
        this.result = result;
        this.errors = errors != null ? errors : new ArrayList<>();
    }

    public Object getResult() {
        return result;
    }

    public void setResult(Object result) {
        this.result = result;
    }

    public List<ApiError> getErrors() {
        return errors;
    }

    public void setErrors(List<ApiError> errors) {
        this.errors = errors;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QueryResponse that = (QueryResponse) o;
        return Objects.equals(result, that.result) && Objects.equals(errors, that.errors);
    }

    @Override
    public int hashCode() {
        return Objects.hash(result, errors);
    }

    @Override
    public String toString() {
        return "QueryResponse{" +
                "result=" + result +
                ", errors=" + errors +
                '}';
    }
}
