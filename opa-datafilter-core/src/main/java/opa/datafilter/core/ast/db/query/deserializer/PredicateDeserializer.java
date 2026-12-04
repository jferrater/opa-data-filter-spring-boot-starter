package opa.datafilter.core.ast.db.query.deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import opa.datafilter.core.ast.db.query.model.response.Predicate;
import opa.datafilter.core.ast.db.query.model.response.Term;
import opa.datafilter.core.ast.db.query.model.response.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static opa.datafilter.core.ast.db.query.model.OpaConstants.*;

/**
 * Deserializes OPA Compile API {@link Predicate} response.
 * Handles single-term objects, term arrays, negated expressions, and scalar types (number, float, boolean, string, null).
 *
 * @author joffryferrater
 */
public class PredicateDeserializer extends JsonDeserializer<Predicate> {

    private static final Logger LOGGER = LoggerFactory.getLogger(PredicateDeserializer.class);

    @Override
    public Predicate deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
        ObjectCodec objectCodec = jsonParser.getCodec();
        JsonNode jsonNode = objectCodec.readTree(jsonParser);
        if (jsonNode == null || jsonNode.isNull()) {
            return null;
        }

        JsonNode termsNode = jsonNode.get(TERMS);
        List<Term> terms = new ArrayList<>();
        if (termsNode != null) {
            if (termsNode.isArray()) {
                for (JsonNode termNode : termsNode) {
                    Term term = deserializeTerm(termNode);
                    if (term != null) {
                        terms.add(term);
                    }
                }
            } else if (termsNode.isObject()) {
                // Single-term expression in OPA (e.g. standalone boolean or reference check)
                Term term = deserializeTerm(termsNode);
                if (term != null) {
                    terms.add(term);
                }
            }
        }

        Predicate predicate = new Predicate();
        JsonNode indexNode = jsonNode.get(INDEX);
        if (indexNode != null && indexNode.isInt()) {
            predicate.setIndex(indexNode.asInt());
        }

        JsonNode negatedNode = jsonNode.get(NEGATED);
        if (negatedNode != null && negatedNode.isBoolean()) {
            predicate.setNegated(negatedNode.asBoolean());
        }

        predicate.setTerms(terms);
        return predicate;
    }

    private Term deserializeTerm(JsonNode termNode) {
        if (termNode == null || termNode.isNull()) {
            return null;
        }
        Term term = new Term();
        JsonNode typeNode = termNode.get(TYPE);
        if (typeNode != null) {
            term.setType(typeNode.asText());
        }
        if (NULL_TYPE.equals(term.getType())) {
            term.setValue(null);
            return term;
        }
        JsonNode valueNode = termNode.get(VALUE);
        if (valueNode != null) {
            if (valueNode.isArray()) {
                term.setValue(addValuesToList(valueNode));
            } else {
                setValueForTerm(valueNode, term);
            }
        }
        return term;
    }

    private List<Value> addValuesToList(JsonNode valueNodes) {
        List<Value> valueList = new ArrayList<>();
        for (JsonNode valueNode : valueNodes) {
            Value value = getValue(valueNode);
            valueList.add(value);
        }
        return valueList;
    }

    private Value getValue(JsonNode valueNode) {
        Value value = new Value();
        JsonNode typeNode = valueNode.get(TYPE);
        String valueType = typeNode != null ? typeNode.asText() : STRING;
        value.setType(valueType);
        JsonNode nodeValue = valueNode.get(VALUE);
        if (nodeValue == null || nodeValue.isNull()) {
            value.setValues(null);
            return value;
        }

        switch (valueType) {
            case NUMBER:
                if (nodeValue.isFloatingPointNumber() || nodeValue.isDouble()) {
                    value.setValues(nodeValue.asDouble());
                } else {
                    value.setValues(nodeValue.asLong());
                }
                break;
            case BOOLEAN:
                value.setValues(nodeValue.asBoolean());
                break;
            case NULL_TYPE:
                value.setValues(null);
                break;
            case STRING:
            case VAR:
            default:
                value.setValues(nodeValue.asText());
                break;
        }
        return value;
    }

    private void setValueForTerm(JsonNode jsonNode, Term term) {
        if (jsonNode == null || jsonNode.isNull()) {
            term.setValue(null);
        } else if (jsonNode.isBoolean()) {
            term.setValue(jsonNode.asBoolean());
        } else if (jsonNode.isIntegralNumber() || jsonNode.isLong()) {
            term.setValue(jsonNode.asLong());
        } else if (jsonNode.isFloatingPointNumber() || jsonNode.isDouble()) {
            term.setValue(jsonNode.asDouble());
        } else if (jsonNode.isTextual()) {
            term.setValue(jsonNode.asText());
        } else {
            term.setValue(jsonNode.asText());
        }
    }
}
