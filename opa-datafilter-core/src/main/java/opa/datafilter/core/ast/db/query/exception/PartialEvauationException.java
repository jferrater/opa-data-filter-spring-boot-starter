package opa.datafilter.core.ast.db.query.exception;

/**
 * @author joffryferrater
 * @deprecated Use {@link PartialEvaluationException} instead. Preserved for backwards compatibility.
 */
@Deprecated
public class PartialEvauationException extends RuntimeException {

    public PartialEvauationException(String message) {
        super(message);
    }

    public PartialEvauationException(String message, Throwable cause) {
        super(message, cause);
    }
}
