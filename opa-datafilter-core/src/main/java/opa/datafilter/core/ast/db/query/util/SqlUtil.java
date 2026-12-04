package opa.datafilter.core.ast.db.query.util;

import opa.datafilter.core.ast.db.query.elements.LogicalOperation;
import opa.datafilter.core.ast.db.query.elements.SqlPredicate;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Utility class for formatting SQL queries, escaping values, and extracting table names.
 *
 * @author joffryferrater
 */
public class SqlUtil {

    private SqlUtil() {
        // utility class
    }

    public static String concat(List<String> strings, String separator) {
        if (strings == null || strings.isEmpty()) {
            return null;
        }
        List<String> validStrings = strings.stream()
                .filter(Objects::nonNull)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toList());
        if (validStrings.isEmpty()) {
            return null;
        }
        return String.join(separator, validStrings);
    }

    /**
     * Extracts table/collection name from an unknown path (e.g. "data.pets" -> "pets", "pets" -> "pets").
     */
    public static String getTableName(String opaUnknownPropertyValue) {
        if (opaUnknownPropertyValue == null || opaUnknownPropertyValue.isBlank()) {
            return "*";
        }
        String path = opaUnknownPropertyValue.trim();
        if (path.startsWith("data.")) {
            path = path.substring("data.".length());
        }
        String[] segments = path.split("\\.");
        return segments[0];
    }

    public static String concatByAndOperation(List<SqlPredicate> predicates) {
        if (predicates == null || predicates.isEmpty()) {
            return null;
        }
        List<SqlPredicate> validPredicates = predicates.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (validPredicates.isEmpty()) {
            return null;
        }

        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("(");
        for (int i = 0; i < validPredicates.size(); i++) {
            SqlPredicate predicate = validPredicates.get(i);
            stringBuilder.append(formatCondition(predicate));
            if (i < validPredicates.size() - 1) {
                stringBuilder.append(" ").append(LogicalOperation.AND.name()).append(" ");
            }
        }
        stringBuilder.append(")");
        return stringBuilder.toString();
    }

    private static String formatCondition(SqlPredicate predicate) {
        String left = predicate.getLeftExpression();
        String op = predicate.getOperator();
        Object right = predicate.getRightExpression();

        if ("IN".equals(op) && right instanceof List) {
            String inValues = ((List<?>) right).stream()
                    .map(SqlUtil::formatRightExpression)
                    .collect(Collectors.joining(", "));
            return left + " IN (" + inValues + ")";
        }

        if (right == null) {
            if ("=".equals(op)) {
                return left + " IS NULL";
            } else if ("<>".equals(op) || "!=".equals(op)) {
                return left + " IS NOT NULL";
            }
        }

        return left + " " + op + " " + formatRightExpression(right);
    }

    private static String formatRightExpression(Object rightExpression) {
        if (rightExpression == null) {
            return "NULL";
        }
        if (rightExpression instanceof Number || rightExpression instanceof Boolean) {
            return String.valueOf(rightExpression);
        }
        // Escape single quotes for SQL safety
        String str = String.valueOf(rightExpression);
        return "'" + str.replace("'", "''") + "'";
    }
}
