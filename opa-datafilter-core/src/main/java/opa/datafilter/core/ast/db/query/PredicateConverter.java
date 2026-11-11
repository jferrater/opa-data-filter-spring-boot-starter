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

import static opa.datafilter.core.ast.db.query.model.OpaConstants.*;

/**
 * @author joffryferrater
 *
 * Converts Open Policy Agent Abstract Syntax Tree predicate into SQL predicate.
 */
public class PredicateConverter {

    private static final Logger LOGGER = LoggerFactory.getLogger(PredicateConverter.class);

    private Predicate predicate;

    public PredicateConverter(Predicate predicate) {
        this.predicate = predicate;
    }

    public SqlPredicate astToSqlPredicate() {
        SqlPredicate sqlPredicate = new SqlPredicate();
        List<Term> terms = predicate.getTerms();
        if(terms.isEmpty()) {
            return null;
        }
        Term operator = terms.get(0);
        String operatorString = getOperator(operator);
        sqlPredicate.setOperator(operatorString);
        Object termValue1 = terms.get(1).getValue();
        Object termValue2 = terms.get(2).getValue();
        if(termValue1 instanceof List) {
            String left = getLeftExpressionFromArray(termValue1);
            sqlPredicate.setLeftExpression(left);
            sqlPredicate.setRightExpression(extractRightExpression(termValue2));
        } else if(termValue2 instanceof List){
            String left = getLeftExpressionFromArray(termValue2);
            sqlPredicate.setLeftExpression(left);
            sqlPredicate.setRightExpression(extractRightExpression(termValue1));
        } else {
            LOGGER.warn("Unable to identify the left and right expressions of the predicate");
        }
        String toString = sqlPredicate.toString();
        LOGGER.info("SQL predicate: {}", toString);
        return sqlPredicate;
    }

    String getLeftExpressionFromArray(Object termValue) {
        List<?> valueList = (List<?>) termValue;
        Object firstObj = valueList.get(1);
        Object secondObj = valueList.get(3);
        return extractValueString(firstObj) + "." + extractValueString(secondObj);
    }

    String getOperator(Term term) {
        Object termValue = term.getValue();
        Object valueObject;
        if (termValue instanceof List) {
            List<?> valueList = (List<?>) termValue;
            valueObject = valueList.get(0);
        } else {
            valueObject = termValue;
        }
        String value = extractValueString(valueObject);
        return getOperatorFromValue(value);
    }

    private String extractValueString(Object obj) {
        if (obj instanceof Value) {
            return String.valueOf(((Value) obj).getValues());
        } else if (obj instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) obj;
            Object val = map.get("value");
            if (val == null) {
                val = map.get("values");
            }
            return String.valueOf(val);
        }
        return String.valueOf(obj);
    }

    private Object extractRightExpression(Object obj) {
        if (obj instanceof Value) {
            return ((Value) obj).getValues();
        } else if (obj instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) obj;
            Object val = map.get("value");
            return val != null ? val : map.get("values");
        }
        return obj;
    }

    String getOperatorFromValue(String value) {
        String operator = null;
        switch (value) {
            case EQ:
                operator = "=";
                break;
            case GT:
                operator = ">";
                break;
            case GTE:
                operator = ">=";
                break;
            case LT:
                operator = "<";
                break;
            case LTE:
                operator = "<=";
                break;
            default:
                LOGGER.warn("Operator '{}' is not yet supported", value);
        }
        return operator;
    }
}

