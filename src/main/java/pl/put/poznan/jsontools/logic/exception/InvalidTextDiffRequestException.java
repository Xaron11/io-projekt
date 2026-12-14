package pl.put.poznan.jsontools.logic.exception;

/**
 * Thrown when a text comparison request does not contain both texts.
 */
public class InvalidTextDiffRequestException extends RuntimeException {
    /**
     * Creates an exception with the given message.
     *
     * @param message error description returned to the client
     */
    public InvalidTextDiffRequestException(String message) {
        super(message);
    }
}
