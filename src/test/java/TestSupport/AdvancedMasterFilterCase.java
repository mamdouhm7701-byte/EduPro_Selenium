package TestSupport;

import java.util.List;

public record AdvancedMasterFilterCase(
    String module, String kind, String screen, String endpoint, String id, String field)
    implements DocumentedCase {
  public String label() {
    return switch (field) {
      case "studentCode", "employeeCode" -> "الكود";
      case "studentName", "employeeName", "arabicName" -> "الاسم العربي";
      case "englishName" -> "الاسم الإنجليزي";
      case "identityNumber" -> "رقم الهوية";
      case "mobileNumber" -> "الموبايل";
      case "nationality" -> "الجنسية";
      case "gender" -> "النوع";
      case "stage" -> "المرحلة";
      case "row" -> "الصف";
      case "class" -> "الفصل";
      case "guardianCode" -> "كود ولي الأمر";
      case "guardianName" -> "اسم ولي الأمر";
      case "guardianIdentityNumber" -> "هوية ولي الأمر";
      case "motherName" -> "اسم الأم";
      case "department" -> "الإدارة";
      case "division" -> "القسم";
      case "job" -> "الوظيفة";
      case "category" -> "التصنيف";
      case "barcode" -> "الباركود";
      case "store" -> "المخزن المرتبط بالصنف";
      case "conflict" -> "دمج فلترين متعارضين";
      case "reset" -> "مسح الفلاتر";
      default -> field;
    };
  }

  public CaseNarrative narrative() {
    return new CaseNarrative(
        id,
        screen + " — فلتر " + label(),
        "إثبات إدخال الفلتر الصحيح واستبعاد السجل غير المطابق دون تغيير البيانات.",
        "C0؛ سجلان مملوكان للاختبار AوB. لا تعتمد الحالة على سجل أعدته حالة أخرى. في الصف والفصل يتشارك السجلان الأب المطلوب مع اختلاف القيمة المستهدفة.",
        "قيمة مختلفة لكل سجل في " + label() + "؛ الأسماء العربية والإنجليزية مختلفة أيضًا.",
        List.of(
            "جهز السجلين بالقيم والتبعيات الصحيحة",
            "افتح لوحة الفلاتر في " + screen,
            "طبّق " + label() + " مع متطلباته المتسلسلة عند وجودها",
            "قارن ظهور Aواستبعاد B؛ في التعارض لا تظهر أي نتيجة؛ في المسح يعود السجلان",
            "اقرأ السجلين من جديد وقارن جميع البيانات بالأصل"),
        "النتائج تطابق شروط الفلتر مجتمعة. لا تتغير بيانات أي من السجلين.");
  }

  @Override
  public String toString() {
    return id + " " + screen + " " + label();
  }
}
