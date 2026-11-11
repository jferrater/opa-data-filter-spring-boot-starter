package opa.datafilter.core.ast.db.query.exception;

/**
 * Exception thrown when OPA partial evaluation cannot be evaluated or yields an empty/denied result.
 *
 * @author joffryferrater
 */
public class PartialEvaluationException extends PartialEvauationException {

    public PartialEvaluationException(String message) {
        super(message);
    }

    public PartialEvaluationException(String message, Throwable cause) {
        super(message, cause);
    }
}
