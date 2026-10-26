package EduPro.Utilities;

import java.time.LocalDate;

public final class DateValues {
  private DateValues() {}

  public static boolean represents(String displayed, LocalDate expected) {
    if (displayed == null || displayed.isBlank()) return false;
    // The ar-EG picker emits D/M/YYYYwith directional marks; its visual RTL order can look
    // year-first.
    String[] parts =
        displayed.replaceAll("[\u200e\u200f\u061c]", "").strip().replace('-', '/').split("/", -1);
    if (parts.length != 3) return false;
    boolean yearFirst = parts[0].length() == 4, dayFirst = parts[2].length() == 4;
    if (!yearFirst && !dayFirst) return false;
    try {
      return LocalDate.of(
              Integer.parseInt(parts[yearFirst ? 0 : 2]),
              Integer.parseInt(parts[1]),
              Integer.parseInt(parts[yearFirst ? 2 : 0]))
          .equals(expected);
    } catch (java.time.DateTimeException | NumberFormatException invalid) {
      return false;
    }
  }
}
