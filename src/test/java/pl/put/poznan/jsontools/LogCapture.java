package pl.put.poznan.jsontools;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.LoggerFactory;

/**
 * Captures the log of one class for the duration of a test.
 *
 * <p>Attaches a Logback appender to the logger of a class and forces that logger to DEBUG, so that
 * every level is recorded whatever the configuration says. Closing restores the previous level, so
 * use it in a try-with-resources block: a failing assertion then still detaches the appender.
 */
public final class LogCapture implements AutoCloseable {

    /** Logger the appender is attached to. */
    private final Logger logger;

    /** Appender collecting the logged events. */
    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();

    /** Level of the logger before it was forced to DEBUG. */
    private final Level previousLevel;

    private LogCapture(Class<?> type) {
        this.logger = (Logger) LoggerFactory.getLogger(type);
        this.previousLevel = logger.getLevel();
        logger.setLevel(Level.DEBUG);
        appender.start();
        logger.addAppender(appender);
    }

    /**
     * Starts capturing the log of a class.
     *
     * @param type class whose logger is captured
     * @return capture to close when the test ends
     */
    public static LogCapture of(Class<?> type) {
        return new LogCapture(type);
    }

    /**
     * Returns the messages logged at one level, with the {@code {}} placeholders already filled in.
     *
     * @param level level to filter by
     * @return formatted messages, in the order they were logged
     */
    public List<String> messages(Level level) {
        return appender.list.stream()
                .filter(event -> event.getLevel() == level)
                .map(ILoggingEvent::getFormattedMessage)
                .collect(Collectors.toList());
    }

    /** Detaches the appender and restores the previous level of the logger. */
    @Override
    public void close() {
        logger.detachAppender(appender);
        appender.stop();
        logger.setLevel(previousLevel);
    }
}
