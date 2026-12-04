package opa.datafilter.core.ast.db.query.model;

/**
 * Constants used in OPA AST parsing and conversion.
 *
 * @author joffryferrater
 */
public class OpaConstants {

    private OpaConstants() {
        // utility class
    }

    public static final String TYPE = "type";
    public static final String VALUE = "value";
    public static final String TERMS = "terms";
    public static final String VAR = "var";
    public static final String REF = "ref";
    public static final String INDEX = "index";
    public static final String NUMBER = "number";
    public static final String STRING = "string";
    public static final String BOOLEAN = "boolean";
    public static final String NULL_TYPE = "null";
    public static final String NEGATED = "negated";
    public static final String DATA = "data";

    // Comparison operators in OPA AST
    public static final String EQ = "eq";
    public static final String EQUAL = "equal";
    public static final String NEQ = "neq";
    public static final String GT = "gt";
    public static final String GTE = "gte";
    public static final String LT = "lt";
    public static final String LTE = "lte";

    // OPA internal builtins
    public static final String INTERNAL = "internal";
    public static final String MEMBER_2 = "member_2";
}
