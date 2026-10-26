package TestSupport;

import java.util.List;

/** Human-readable contract independent of Selenium and fixture implementation details. */
public record CaseNarrative(
    String id,
    String title,
    String purpose,
    String prerequisites,
    String data,
    List<String> steps,
    String expected) {
  public String text() {
    var out =
        new StringBuilder("رقم الحالة: ")
            .append(id)
            .append("\nما الذي نختبره؟ ")
            .append(purpose)
            .append("\nالمتطلبات: ")
            .append(prerequisites)
            .append("\nبيانات الاختبار: ")
            .append(data)
            .append("\nالخطوات:\n");
    for (int i = 0; i < steps.size(); i++)
      out.append(i + 1).append(". ").append(steps.get(i)).append('\n');
    return out.append("المتوقع: ").append(expected).toString();
  }
}
