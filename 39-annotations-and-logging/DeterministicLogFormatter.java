import java.util.logging.Formatter;
import java.util.logging.LogRecord;

/** Formats records without timestamps or environment-dependent details. */
public final class DeterministicLogFormatter extends Formatter {
    @Override
    public String format(LogRecord record) {
        String thrown = record.getThrown() == null
                ? ""
                : "|" + record.getThrown().getClass().getSimpleName();
        return record.getLevel() + "|" + formatMessage(record) + thrown;
    }
}