package pl.put.poznan.jsontools.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.jsontools.logic.JsonDocument;
import pl.put.poznan.jsontools.logic.JsonDocumentSerializer;
import pl.put.poznan.jsontools.logic.OutputFormat;
import pl.put.poznan.jsontools.logic.TransformChainBuilder;
import pl.put.poznan.jsontools.logic.TransformOptions;
import pl.put.poznan.jsontools.logic.exception.InvalidJsonException;

/**
 * REST endpoint {@code /api/json} for transforming JSON documents.
 */
@RestController
@RequestMapping("/api/json")
public class JsonToolsController {

    private static final Logger logger = LoggerFactory.getLogger(JsonToolsController.class);
    private static final ObjectMapper mapper =
            new ObjectMapper().enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    private static final TransformChainBuilder chainBuilder = TransformChainBuilder.withDefaultTransforms();
    private static final JsonDocumentSerializer serializer = new JsonDocumentSerializer();

    /**
     * Transforms the JSON document from the request body,
     * e.g. {@code POST /api/json?keep=id,name} or {@code POST /api/json?remove=id}. Each transform has its own parameter;
     * without parameters the document is returned in compact form.
     *
     * @param json   JSON document
     * @param keep   comma-separated names of the properties to keep (optional, enables the keep transform)
     * @param remove comma-separated names of the properties to remove (optional, enables the remove transform)
     * @param format requested output format: {@code minify} or {@code pretty} (optional, enables the matching transform)
     * @return transformed JSON
     * @throws JsonProcessingException if the body is not valid JSON
     */
    @PostMapping(consumes = "application/json", produces = "application/json")
    public String transform(
            @RequestBody String json,
            @RequestParam(value = "keep", required = false) String[] keep,
            @RequestParam(value = "remove", required = false) String[] remove,
            @RequestParam(value = "format", required = false) String format)
            throws JsonProcessingException {

        JsonNode rootJsonNode = mapper.readTree(json);

        if (rootJsonNode.isMissingNode()) {
            throw new InvalidJsonException("Request body is empty");
        }

        logger.debug(rootJsonNode.toString());

        JsonDocument document = new JsonDocument(rootJsonNode, OutputFormat.COMPACT);
        TransformOptions options =
                TransformOptions.none().withKeep(keep).withRemove(remove).withFormat(format);

        return serializer.serialize(chainBuilder.build(options).apply(document));
    }
}
