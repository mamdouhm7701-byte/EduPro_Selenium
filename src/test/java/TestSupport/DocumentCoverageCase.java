package TestSupport;

import java.util.List;

public record DocumentCoverageCase(
    String module, String kind, String screen, String endpoint, String id, String operation)
    implements DocumentedCase {
  public CaseNarrative narrative() {
    String pre =
        "حساب QA؛ فرع محدد وأحدث سنة؛ مستند وتبعيات مستقلة بنفس العلامة. لا يوجد تحصيل أو دفع خارجي أو ترحيل ضريبي.";
    return switch (operation) {
      case "cancelNewDocument" ->
          new CaseNarrative(
              id,
              screen + " — ترك الإضافة دون حفظ",
              "التأكد أن ملء مستند لا ينشئ حركة مالية قبل الحفظ.",
              pre,
              "طالب/موظف وخدمة/بند مستقلون؛ بيانات صحيحة وعلامة فريدة في الملاحظات",
              List.of(
                  "افتح مستندًا جديدًا في " + screen,
                  "املأ البيانات والتفاصيل الصحيحة",
                  "ارجع إلى القائمة دون الضغط على حفظ",
                  "ابحث في البيانات المحفوظة عن العلامة الفريدة"),
              "لا يوجد مستند جديد ولا روابط مالية ناشئة عنه.");
      case "cancelDocumentEdit" ->
          new CaseNarrative(
              id,
              screen + " — ترك التعديل دون حفظ",
              "التأكد من بقاء المستند الأصلي عند الرجوع دون حفظ.",
              pre,
              "مستند محفوظ مستقل؛ ملاحظات مختلفة أو قيمة35لحركة استحقاق/استقطاع",
              List.of(
                  "احفظ مستندًا صحيحًا وخذ نسخة من قيمه",
                  "افتح نفس المعرف للتعديل",
                  "غيّر الملاحظات أو قيمة حركة الاستحقاق/الاستقطاع",
                  "ارجع إلى القائمة دون حفظ وأعد قراءة المستند"),
              "كل قيم المستند وروابطه المحفوظة تظل مساوية للنسخة الأصلية.");
      case "cancelDocumentDelete" ->
          new CaseNarrative(
              id,
              screen + " — إلغاء تأكيد الحذف",
              "التأكد أن إلغاء التأكيد يبقي نفس المستند وقيمه.",
              pre,
              "مستند مستقل محفوظ وله كود ومعرف معروفان",
              List.of(
                  "احفظ مستندًا صحيحًا",
                  "اضغط حذف لنفس المعرف أو الكود",
                  "اختر إلغاء من رسالة التأكيد",
                  "أعد قراءة المستند وقارن القيم والروابط"),
              "يبقى المستند بنفس المعرف وجميع القيم والروابط الأصلية.");
      default -> throw new IllegalArgumentException(operation);
    };
  }

  @Override
  public String toString() {
    return id + " " + screen + " " + operation;
  }
}
