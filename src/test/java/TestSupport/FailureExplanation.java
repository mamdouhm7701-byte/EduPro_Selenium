package TestSupport;

/** Explains observed evidence without claiming an unproven backend root cause. */
public final class FailureExplanation {
  private FailureExplanation() {}

  public static String explain(Throwable failure) {
    if (failure == null) return "لم يتوفر خطأ أصلي؛ راجع سجل التنفيذ وحالة التجهيز.";
    String message = String.valueOf(failure.getMessage());
    String meaning;
    if (message.contains("Fixture cleanup"))
      meaning =
          "تعذر تنظيف بعض بيانات الاختبار بعد تنفيذ الحالة. سجل الاسترجاع محفوظ؛ لا تحذف التبعيات قبل حسم حالة المستند. راجع الأخطاء الفرعية لمعرفة استجابة الخدمة الفعلية.";
    else if (failure instanceof AssertionError)
      meaning =
          "القيمة أو السلوك الفعلي لم يطابق النتيجة المتوقعة. راجع المقارنة الأصلية أدناه؛ هذا لا يثبت وحده سبب العيب داخل الخادم.";
    else if (failure instanceof org.openqa.selenium.TimeoutException)
      meaning =
          "انتهت مهلة انتظار عنصر أو نتيجة. راجع الصورة ورسائل التحقق: قد يكون تحميلًا لم يكتمل، أو اختلافًا بالواجهة، أو رفضًا لم تُلتقط رسالته بعد.";
    else if (failure instanceof ApiFailure)
      meaning =
          "طلب تجهيز أو قراءة أو تنظيف رجع بخطأ من الخدمة. العملية التي تختبرها الحالة قد لا تكون بدأت؛ راجع مسار الطلب والكود الأصلي.";
    else if (message.contains("Application rejected save"))
      meaning =
          "البرنامج أظهر رسالة رفض للحفظ. راجع نص الرسالة الأصلي؛ لا تعتبر الحالة محفوظة لمجرد الضغط على الزر.";
    else
      meaning =
          "توقف التنفيذ بخطأ تقني. راجع آخر خطوة والصورة والخطأ الأصلي لتحديد هل المشكلة في التطبيق أو البيانات أو أداة الاختبار.";
    return "شرح مبسط: "
        + meaning
        + "\nنوع الخطأ: "
        + failure.getClass().getSimpleName()
        + "\nالرسالة الأصلية: "
        + message;
  }
}
