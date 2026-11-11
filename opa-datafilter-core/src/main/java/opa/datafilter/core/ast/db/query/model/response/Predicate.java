package opa.datafilter.core.ast.db.query.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import opa.datafilter.core.ast.db.query.deserializer.PredicateDeserializer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author joffryferrater
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "index",
        "negated",
        "terms"
})
@JsonDeserialize(using = PredicateDeserializer.class)
public class Predicate {

    @JsonProperty("index")
    private int index;
    @JsonProperty("negated")
    private boolean negated = false;
    @JsonProperty("terms")
    private List<Term> terms = new ArrayList<>();

    public Predicate() {
    }

    public Predicate(int index, List<Term> terms) {
        this(index, false, terms);
    }

    public Predicate(int index, boolean negated, List<Term> terms) {
        this.index = index;
        this.negated = negated;
        this.terms = terms != null ? terms : new ArrayList<>();
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public boolean isNegated() {
        return negated;
    }

    public void setNegated(boolean negated) {
        this.negated = negated;
    }

    public List<Term> getTerms() {
        return terms;
    }

    public void setTerms(List<Term> terms) {
        this.terms = terms;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Predicate predicate = (Predicate) o;
        return index == predicate.index &&
                negated == predicate.negated &&
                Objects.equals(terms, predicate.terms);
    }

    @Override
    public int hashCode() {
        return Objects.hash(index, negated, terms);
    }

    @Override
    public String toString() {
        return "Predicate{" +
                "index=" + index +
                ", negated=" + negated +
                ", terms=" + terms +
                '}';
    }
}
