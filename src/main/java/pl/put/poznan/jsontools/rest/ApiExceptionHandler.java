package pl.put.poznan.jsontools.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.put.poznan.jsontools.logic.exception.InvalidJsonException;
import pl.put.poznan.jsontools.logic.exception.InvalidTextDiffRequestException;
import pl.put.poznan.jsontools.logic.exception.InvalidTransformOptionsException;

/**
 * Turns client errors into {@code 400} responses of the form {@code {"error": "..."}} and logs each rejected request
 * at WARN.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /** Logger of rejected requests. */
    private static final Logger logger = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /**
     * Returns a {@code 400} response with the parser's message when the request body is not valid JSON.
     *
     * @param e JSON parsing error
     * @param request rejected request
     * @return 400 response
     */
    @ExceptionHandler(JsonProcessingException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson(
            JsonProcessingException e, HttpServletRequest request) {
        return badRequest(request, "Invalid JSON: " + e.getOriginalMessage());
    }

    /**
     * Returns a {@code 400} response when the transform parameters are invalid.
     *
     * @param e invalid transform options
     * @param request rejected request
     * @return 400 response
     */
    @ExceptionHandler(InvalidTransformOptionsException.class)
    public ResponseEntity<Map<String, String>> handleInvalidTransformOption(
            InvalidTransformOptionsException e, HttpServletRequest request) {
        return badRequest(request, e.getMessage());
    }

    /**
     * Returns a {@code 400} response when the request body contains no JSON document.
     *
     * @param e empty request body
     * @param request rejected request
     * @return 400 response
     */
    @ExceptionHandler(InvalidJsonException.class)
    public ResponseEntity<Map<String, String>> handleEmptyJson(InvalidJsonException e, HttpServletRequest request) {
        return badRequest(request, e.getMessage());
    }

    /**
     * Returns a {@code 400} response when the text comparison request lacks a text.
     *
     * @param e text comparison request without both texts
     * @param request rejected request
     * @return 400 response
     */
    @ExceptionHandler(InvalidTextDiffRequestException.class)
    public ResponseEntity<Map<String, String>> handleInvalidTextDiffRequest(
            InvalidTextDiffRequestException e, HttpServletRequest request) {
        return badRequest(request, e.getMessage());
    }

    /**
     * Logs the rejected request and builds the {@code 400} response.
     *
     * @param request rejected request
     * @param error message returned to the client
     * @return 400 response with {@code {"error": error}}
     */
    private static ResponseEntity<Map<String, String>> badRequest(HttpServletRequest request, String error) {
        logger.warn("Rejected {} {}: {}", request.getMethod(), request.getRequestURI(), error);
        return ResponseEntity.badRequest().body(Map.of("error", error));
    }
}
