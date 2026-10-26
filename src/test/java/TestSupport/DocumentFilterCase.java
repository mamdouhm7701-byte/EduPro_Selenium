package TestSupport;

import java.util.List;

public record DocumentFilterCase(
    String module,
    String kind,
    String screen,
    String endpoint,
    String id,
    String operation,
    String route)
    implements DocumentedCase {
  public CaseNarrative narrative() {
    String label =
        switch (operation) {
          case "employee" -> "بحث باسم الموظف واستبعاد موظف آخر";
          case "number" -> "رقم الحركة";
          case "none" -> "رقم غير موجود";
          case "reset" -> "مسح رقم الحركة";
          case "from" -> "من تاريخ شامل ليوم الحد";
          case "to" -> "إلى تاريخ شامل ليوم الحد";
          case "exact" -> "نطاق يوم واحد";
          case "conflict" -> "دمج رقم وتاريخ متعارضين";
          default -> throw new IllegalArgumentException(operation);
        };
    return new CaseNarrative(
        id,
        screen + " — فلتر " + label,
        "إثبات صحة الفلترة واستبعاد غير المطابق مع بقاء المستندات محفوظة.",
        "C0؛ مستندان مستقلان AوBبأكواد مختلفة؛ Aفي DوBفي D+1داخل أحدث فترة مالية.",
        "أكواد وتواريخ مستندات QAتُرفق بنتيجة التنفيذ.",
        List.of(
            "جهز المستندين وتحقق من حفظهما",
            "افتح الاستعراض وأظهر الفلاتر",
            "طبّق " + label,
            "قارن ظهور الكود المطابق واستبعاد الكود الآخر؛ في التعارض أو الرقم غير الموجود لا تظهر نتائج",
            "في المسح أعد إظهار السجلين؛ قارن بياناتهما المحفوظة بالأصل"),
        "الرقم:Aفقط؛ منD+1:Bفقط؛ إلىD:Aفقط؛ اليومD:Aفقط؛ التعارض/الرقم غير الموجود:لا نتائج؛ المسح:عودة AوB. البيانات لا تتغير.");
  }

  @Override
  public String toString() {
    return id + " " + screen + " " + operation;
  }
}
