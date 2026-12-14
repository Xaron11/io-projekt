package pl.put.poznan.jsontools.logic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;

/**
 * Compares two texts (e.g. JSON documents) line by line.
 */
public final class TextDiff {

    /** Logger of this utility. */
    private static final Logger logger = LoggerFactory.getLogger(TextDiff.class);

    /** Utility class, not instantiated. */
    private TextDiff() {}

    /**
     * Compares the lines with the same number. Lines of the longer text that have no counterpart differ,
     * so an empty text (0 lines) differs from every line of the other one.
     * Lines end with {@code \n} or {@code \r\n}. A single trailing line break does not start a new line.
     *
     * @param left first text
     * @param right second text
     * @return numbers (from 1) of the differing lines, in ascending order
     */
    public static List<Integer> differingLines(@NonNull String left, @NonNull String right) {
        Objects.requireNonNull(left, "Left text must not be null");
        Objects.requireNonNull(right, "Right text must not be null");

        final List<String> leftLines = lines(left);
        final List<String> rightLines = lines(right);
        logger.debug("Comparing {} and {} lines", leftLines.size(), rightLines.size());
        final List<Integer> result = new ArrayList<>();
        for (int i = 0; i < Math.max(leftLines.size(), rightLines.size()); i++) {
            if (i >= leftLines.size()
                    || i >= rightLines.size()
                    || !leftLines.get(i).equals(rightLines.get(i))) {
                result.add(i + 1);
            }
        }
        return result;
    }

    /**
     * Splits a text into lines.
     *
     * @param text text to split
     * @return lines without line breaks, without the empty line after a trailing line break
     */
    private static List<String> lines(String text) {
        final List<String> lines = new ArrayList<>(Arrays.asList(text.split("\r?\n", -1)));
        if (lines.get(lines.size() - 1).isEmpty()) {
            lines.remove(lines.size() - 1);
        }
        return lines;
    }
}
