package com.github.jferrater.opa.datafilter.query.service.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * @author joffryferrater
 */
@Schema
public class PartialRequest {

    @JsonProperty("query")
    @NotNull
    private String query;
    @JsonProperty("input")
    @NotNull
    private Map<String, Object> input;
    @NotNull
    @JsonProperty("unknowns")
    private Set<String> unknowns;

    public PartialRequest() {
    }

    public PartialRequest(String query, Map<String, Object> input, Set<String> unknowns) {
        this.query = query;
        this.input = input;
        this.unknowns = unknowns;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public Map<String, Object> getInput() {
        return input;
    }

    public void setInput(Map<String, Object> input) {
        this.input = input;
    }

    public Set<String> getUnknowns() {
        return unknowns;
    }

    public void setUnknowns(Set<String> unknowns) {
        this.unknowns = unknowns;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PartialRequest that = (PartialRequest) o;
        return Objects.equals(query, that.query) &&
                Objects.equals(input, that.input) &&
                Objects.equals(unknowns, that.unknowns);
    }

    @Override
    public int hashCode() {
        return Objects.hash(query, input, unknowns);
    }

    @Override
    public String toString() {
        return "PartialRequest{" +
                "query='" + query + '\'' +
                ", input=" + input +
                ", unknowns=" + unknowns +
                '}';
    }
}
