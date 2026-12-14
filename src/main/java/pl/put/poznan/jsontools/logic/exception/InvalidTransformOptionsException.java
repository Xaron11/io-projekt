package pl.put.poznan.jsontools.logic.exception;

/**
 * Thrown when the requested transform options are invalid or cannot be used together.
 */
public class InvalidTransformOptionsException extends RuntimeException {
    /**
     * Creates an exception with the given message.
     *
     * @param message error description returned to the client
     */
    public InvalidTransformOptionsException(String message) {
        super(message);
    }
}
