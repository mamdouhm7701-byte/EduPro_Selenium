package EduPro.Models;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public record DocumentData(
    String notes,
    Map<String, String> fields,
    Map<String, String> choices,
    Map<String, LocalDate> dates,
    String student,
    String service,
    String safe,
    StockLine stockLine) {
  public static DocumentData notes(String notes) {
    return new DocumentData(
        notes,
        new LinkedHashMap<>(),
        new LinkedHashMap<>(),
        new LinkedHashMap<>(),
        null,
        null,
        null,
        null);
  }
}
