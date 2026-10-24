package EduPro.Utilities;
import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;
import java.util.regex.Pattern;
public final class FiscalPeriods {
    private FiscalPeriods() {}
    public static String latest(Collection<String> labels) {
        return labels.stream().map(FiscalPeriods::parse).flatMap(Optional::stream)
                .max(Comparator.comparingInt(Period::start).thenComparingInt(Period::end))
                .orElseThrow(() -> new IllegalArgumentException("No valid fiscal period is available"))
                .label();
    }
    private static Optional<Period> parse(String label) {
        if (label == null) return Optional.empty();
        var match = Pattern.compile("^(\\d{4})(?:/(\\d{4}))?$").matcher(label.trim());
        if (!match.matches()) return Optional.empty();
        int start = Integer.parseInt(match.group(1));
        int end = match.group(2) == null ? start : Integer.parseInt(match.group(2));
        return start >= 1900 && end >= start && end <= start + 1
                ? Optional.of(new Period(label.trim(), start, end)) : Optional.empty();
    }
    private record Period(String label, int start, int end) {}
}
