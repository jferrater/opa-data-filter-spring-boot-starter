package opa.datafilter.core.ast.db.query;

import opa.datafilter.core.ast.db.query.elements.SqlPredicate;
import opa.datafilter.core.ast.db.query.model.response.Predicate;
import opa.datafilter.core.ast.db.query.model.response.Term;
import opa.datafilter.core.ast.db.query.model.response.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static opa.datafilter.core.ast.db.query.model.OpaConstants.*;

/**
 * Converts Open Policy Agent Abstract Syntax Tree predicate into a {@link SqlPredicate}.
 * Handles inverted operands, negated expressions, multi-segment nested references, and OPA comparison operators.
 *
 * @author joffryferrater
 */
public class PredicateConverter {

    private static final Logger LOGGER = LoggerFactory.getLogger(PredicateConverter.class);

    private final Predicate predicate;

    public PredicateConverter(Predicate predicate) {
        this.predicate = predicate;
    }

    public SqlPredicate astToSqlPredicate() {
        if (predicate == null) {
            return null;
        }
        List<Term> terms = predicate.getTerms();
        if (terms == null || terms.isEmpty()) {
            return null;
        }
        Term operatorTerm = terms.get(0);
        String operatorString = getOperator(operatorTerm);
        if (operatorString == null) {
            LOGGER.warn("Unable to resolve operator for term: {}", operatorTerm);
            return null;
        }

        if (terms.size() < 3) {
            LOGGER.warn("Predicate terms list does not contain at least 3 terms (operator + 2 operands): {}", terms);
            return null;
        }

        if ("IN".equals(operatorString)) {
            String left = getLeftExpressionFromArray(terms.get(1).getValue());
            List<Object> values = extractArrayValues(terms.get(2));
            if (values == null || values.isEmpty()) {
                return null;
            }
            SqlPredicate inPredicate = new SqlPredicate();
            inPredicate.setLeftExpression(left);
            inPredicate.setOperator("IN");
            inPredicate.setRightExpression(values);
            LOGGER.info("Converted SQL predicate: {}", inPredicate);
            return inPredicate;
        }

        SqlPredicate sqlPredicate = new SqlPredicate();
        Object termValue1 = terms.get(1).getValue();
        Object termValue2 = terms.get(2).getValue();

        boolean isTerm1Ref = isReference(terms.get(1));
        boolean isTerm2Ref = isReference(terms.get(2));

        if (isTerm1Ref) {
            String left = getLeftExpressionFromArray(termValue1);
            sqlPredicate.setLeftExpression(left);
            sqlPredicate.setRightExpression(extractRightExpression(termValue2));
            sqlPredicate.setOperator(predicate.isNegated() ? negateOperator(operatorString) : operatorString);
        } else if (isTerm2Ref) {
            // Operands are inverted in the policy (e.g., "10 < pets.age" -> "pets.age > 10")
            String left = getLeftExpressionFromArray(termValue2);
            sqlPredicate.setLeftExpression(left);
            sqlPredicate.setRightExpression(extractRightExpression(termValue1));
            String inverted = invertOperator(operatorString);
            sqlPredicate.setOperator(predicate.isNegated() ? negateOperator(inverted) : inverted);
        } else {
            LOGGER.warn("Unable to identify left (reference) expression in terms: {}", terms);
            return null;
        }

        LOGGER.info("Converted SQL predicate: {}", sqlPredicate);
        return sqlPredicate;
    }

    private boolean isReference(Term term) {
        if (term == null) {
            return false;
        }
        if (REF.equalsIgnoreCase(term.getType())) {
            return true;
        }
        return term.getValue() instanceof List;
    }

    /**
     * Resolves reference paths like "data.pets[$02].owner" or "data.pets[$02].address.city"
     * into database table and column dot-notated path (e.g. "pets.owner" or "pets.address.city").
     */
    String getLeftExpressionFromArray(Object termValue) {
        if (!(termValue instanceof List)) {
            return String.valueOf(termValue);
        }
        List<?> valueList = (List<?>) termValue;
        if (valueList.isEmpty()) {
            return "";
        }

        List<String> pathSegments = new ArrayList<>();
        for (int i = 0; i < valueList.size(); i++) {
            Object obj = valueList.get(i);
            String seg = extractValueString(obj);
            if (seg == null || seg.isBlank()) {
                continue;
            }
            // Skip the leading "data" root identifier
            if (i == 0 && DATA.equalsIgnoreCase(seg)) {
                continue;
            }
            // Skip compiler-generated iteration variables (e.g. "$0", "$02", "i1")
            if (isCompilerVariable(obj, seg)) {
                continue;
            }
            pathSegments.add(seg);
        }

        if (pathSegments.isEmpty()) {
            return "";
        }
        return String.join(".", pathSegments);
    }

    private boolean isCompilerVariable(Object obj, String val) {
        if (val.startsWith("$")) {
            return true;
        }
        if (obj instanceof Value) {
            String type = ((Value) obj).getType();
            if (VAR.equalsIgnoreCase(type) && val.matches("^[a-zA-Z][0-9]+$")) {
                // e.g. "i1", "v0"
                return true;
            }
        } else if (obj instanceof Map) {
            Object type = ((Map<?, ?>) obj).get(TYPE);
            if (VAR.equalsIgnoreCase(String.valueOf(type)) && val.matches("^[a-zA-Z][0-9]+$")) {
                return true;
            }
        }
        return false;
    }

    String getOperator(Term term) {
        if (term == null) {
            return null;
        }
        Object termValue = term.getValue();
        // Detect internal.member_2 — OPA's representation of the `in` operator
        if (termValue instanceof List) {
            List<?> valueList = (List<?>) termValue;
            if (valueList.size() == 2) {
                String seg0 = extractValueString(valueList.get(0));
                String seg1 = extractValueString(valueList.get(1));
                if (INTERNAL.equals(seg0) && MEMBER_2.equals(seg1)) {
                    return "IN";
                }
            }
        }
        Object valueObject;
        if (termValue instanceof List) {
            List<?> valueList = (List<?>) termValue;
            valueObject = valueList.isEmpty() ? null : valueList.get(0);
        } else {
            valueObject = termValue;
        }
        String value = extractValueString(valueObject);
        return getOperatorFromValue(value);
    }

    String getOperatorFromValue(String value) {
        if (value == null) {
            return null;
        }
        switch (value.toLowerCase()) {
            case EQ:
            case EQUAL:
            case "==":
            case "=":
                return "=";
            case NEQ:
            case "!=":
            case "<>":
                return "<>";
            case GT:
            case ">":
                return ">";
            case GTE:
            case ">=":
                return ">=";
            case LT:
            case "<":
                return "<";
            case LTE:
            case "<=":
                return "<=";
            default:
                LOGGER.warn("Operator '{}' is not supported", value);
                return null;
        }
    }

    private String invertOperator(String operator) {
        switch (operator) {
            case "<":
                return ">";
            case "<=":
                return ">=";
            case ">":
                return "<";
            case ">=":
                return "<=";
            case "=":
            case "<>":
            default:
                return operator;
        }
    }

    private String negateOperator(String operator) {
        switch (operator) {
            case "=":
                return "<>";
            case "<>":
                return "=";
            case ">":
                return "<=";
            case ">=":
                return "<";
            case "<":
                return ">=";
            case "<=":
                return ">";
            default:
                return operator;
        }
    }

    private String extractValueString(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof Value) {
            return String.valueOf(((Value) obj).getValues());
        } else if (obj instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) obj;
            Object val = map.get(VALUE);
            if (val == null) {
                val = map.get("values");
            }
            return val != null ? String.valueOf(val) : null;
        }
        return String.valueOf(obj);
    }

    private List<Object> extractArrayValues(Term arrayTerm) {
        if (arrayTerm == null) {
            return null;
        }
        Object value = arrayTerm.getValue();
        if (!(value instanceof List)) {
            return null;
        }
        return ((List<?>) value).stream()
                .map(item -> {
                    if (item instanceof Map) return ((Map<?, ?>) item).get(VALUE);
                    if (item instanceof Value) return ((Value) item).getValues();
                    return item;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private Object extractRightExpression(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof Value) {
            return ((Value) obj).getValues();
        } else if (obj instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) obj;
            Object val = map.get(VALUE);
            return val != null ? val : map.get("values");
        }
        return obj;
    }
}
