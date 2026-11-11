package opa.datafilter.core.ast.db.query.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author joffryferrater
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result {

    @JsonProperty("queries")
    private List<List<Predicate>> queries = new ArrayList<>();

    public Result() {
    }

    public Result(List<List<Predicate>> queries) {
        this.queries = queries != null ? queries : new ArrayList<>();
    }

    public List<List<Predicate>> getQueries() {
        return queries;
    }

    public void setQueries(List<List<Predicate>> queries) {
        this.queries = queries;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Result result = (Result) o;
        return Objects.equals(queries, result.queries);
    }

    @Override
    public int hashCode() {
        return Objects.hash(queries);
    }

    @Override
    public String toString() {
        return "Result{" +
                "queries=" + queries +
                '}';
    }
}
