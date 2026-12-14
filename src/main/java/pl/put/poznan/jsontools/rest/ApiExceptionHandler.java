package pl.put.poznan.jsontools.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.put.poznan.jsontools.logic.exception.InvalidJsonException;
import pl.put.poznan.jsontools.logic.exception.InvalidTextDiffRequestException;
import pl.put.poznan.jsontools.logic.exception.InvalidTransformOptionsException;

/**
 * Turns client errors into {@code 400} responses of the form {@code {"error": "..."}}.
 */
@RestControllerAdvice
public class ApiExceptionHandler {
    /**
     * Returns a {@code 400} response with the parser's message when the request body is not valid JSON.
     *
     * @param e JSON parsing error
     * @return 400 response
     */
    @ExceptionHandler(JsonProcessingException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson(JsonProcessingException e) {
        return ResponseEntity.badRequest().body(Map.of("error", "Invalid JSON: " + e.getOriginalMessage()));
    }

    /**
     * Returns a {@code 400} response when the transform parameters are invalid.
     *
     * @param e invalid transform options
     * @return 400 response
     */
    @ExceptionHandler(InvalidTransformOptionsException.class)
    public ResponseEntity<Map<String, String>> handleInvalidTransformOption(InvalidTransformOptionsException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    /**
     * Returns a {@code 400} response when the request body contains no JSON document.
     *
     * @param e empty request body
     * @return 400 response
     */
    @ExceptionHandler(InvalidJsonException.class)
    public ResponseEntity<Map<String, String>> handleEmptyJson(InvalidJsonException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    /**
     * Returns a {@code 400} response when the text comparison request lacks a text.
     *
     * @param e text comparison request without both texts
     * @return 400 response
     */
    @ExceptionHandler(InvalidTextDiffRequestException.class)
    public ResponseEntity<Map<String, String>> handleInvalidTextDiffRequest(InvalidTextDiffRequestException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}
