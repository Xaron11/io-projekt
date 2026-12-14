package pl.put.poznan.jsontools.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.jsontools.logic.JsonDocumentParser;
import pl.put.poznan.jsontools.logic.TextDiff;
import pl.put.poznan.jsontools.logic.exception.InvalidJsonException;
import pl.put.poznan.jsontools.logic.exception.InvalidTextDiffRequestException;

/**
 * REST endpoint {@code /api/diff} for comparing two texts line by line.
 */
@RestController
@RequestMapping("/api/diff")
public class TextDiffController {

    /** Logger of this controller. */
    private static final Logger logger = LoggerFactory.getLogger(TextDiffController.class);
    /** Parser of request bodies. */
    private static final JsonDocumentParser parser = new JsonDocumentParser();

    /**
     * Compares the texts from the request body {@code {"left": "...", "right": "..."}}.
     *
     * @param body JSON object with the texts to compare
     * @return {@code {"lines": [...]}} with the numbers (from 1) of the differing lines
     * @throws JsonProcessingException if the body is not valid JSON
     * @throws InvalidJsonException if the body contains no JSON document
     * @throws InvalidTextDiffRequestException if {@code left} or {@code right} is missing or not a string
     */
    @PostMapping(consumes = "application/json", produces = "application/json")
    public Map<String, List<Integer>> diff(@RequestBody String body) throws JsonProcessingException {
        logger.info("Diff request received");

        JsonNode request = parser.parseNode(body);

        if (!request.path("left").isTextual() || !request.path("right").isTextual()) {
            throw new InvalidTextDiffRequestException("Fields left and right must be strings");
        }

        List<Integer> lines = TextDiff.differingLines(
                request.get("left").asText(), request.get("right").asText());
        logger.info("Diff completed, {} differing line(s)", lines.size());
        logger.debug("Differing lines: {}", lines);
        return Map.of("lines", lines);
    }
}
