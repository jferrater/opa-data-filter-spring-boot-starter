package opa.datafilter.core.ast.db.query.model.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.*;

/**
 * @author Reihmon Estremos
 * @author joffryferrater
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "query",
        "input",
        "unknowns"
})
public class PartialRequest {

    private static final String METHOD = "method";
    private static final String PATH = "path";

    @JsonProperty("query")
    private String query;
    @JsonProperty("input")
    private Map<String, Object> input;
    @JsonProperty("unknowns")
    private Set<String> unknowns;

    public PartialRequest() {
    }

    public PartialRequest(String query, Map<String, Object> input, Set<String> unknowns) {
        this.query = query;
        this.input = input;
        this.unknowns = unknowns;
    }

    public static PartialRequestBuilder builder() {
        return new PartialRequestBuilder();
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

    public static class PartialRequestBuilder {

        private String query;
        private Map<String, Object> input;
        private Set<String> unknowns;

        public PartialRequestBuilder query(String query) {
            this.query = query;
            return this;
        }

        public PartialRequestBuilder input(Map<String, Object> input) {
            this.input = input;
            return this;
        }

        public PartialRequestBuilder input(String key, Object value) {
            if (this.input == null) {
                this.input = new HashMap<>();
            }
            this.input.put(key, value);
            return this;
        }

        public PartialRequestBuilder unknowns(Set<String> unknowns) {
            this.unknowns = unknowns;
            return this;
        }

        public PartialRequestBuilder unknown(String unknown) {
            if (this.unknowns == null) {
                this.unknowns = new HashSet<>();
            }
            this.unknowns.add(unknown);
            return this;
        }

        /**
         * Set the query for OPA to partially evaluate and compile
         *
         * @param method http methods
         * @return {@link PartialRequestBuilder}
         */
        public PartialRequestBuilder httpMethod(String method) {
            return this.input(METHOD, method);
        }

        /**
         * Add the list of HTTP path the current user want to access as input of
         * the Partial Request
         *
         * @param paths The list of http path or endpoint the user want to access
         * @return {@link PartialRequestBuilder}
         */
        public PartialRequestBuilder httpPath(List<String> paths) {
            return this.input(PATH, paths);
        }

        public PartialRequest build() {
            return new PartialRequest(query, input, unknowns);
        }
    }
}
