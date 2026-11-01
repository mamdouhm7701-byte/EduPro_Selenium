package EduPro.Tests.Invoices;

import EduPro.System_Modules.Invoices.DeservedFeeConversionPage;
import EduPro.System_Modules.Invoices.DeservedFeeFiltersPage;
import EduPro.System_Modules.Invoices.DeservedFeeFiltersPage.Status;
import TestSupport.*;
import io.qameta.allure.*;
import java.time.LocalDate;
import java.util.*;
import org.testng.Assert;
import org.testng.annotations.*;

@Feature("الرسوم المستحقة — الفلاتر")
public class DeservedFeeFiltersTest extends MasterScenarioTest implements RuntimeCaseDocumentation {
  private record Data(
      FeeConversionFixture a, FeeConversionFixture b, FeeConversionFixture c, LocalDate firstDate) {
    Set<String> codes() {
      return Set.of(a.feeCode(), b.feeCode(), c.feeCode());
    }
  }

  private Data setup(boolean states) {
    LocalDate day = context.startDate().plusDays(2);
    var a = new FeeConversionFixture(fixtures, api, context, null, day);
    var b = new FeeConversionFixture(fixtures, api, context, a.studentRecord(), day.plusDays(1));
    var c = new FeeConversionFixture(fixtures, api, context, a.studentRecord(), day.plusDays(2));
    if (states) {
      var p = new DeservedFeeConversionPage(driver, settings);
      for (var entry : List.of(Map.entry(b, "40"), Map.entry(c, "100"))) {
        var fee = entry.getKey();
        p.openConversionForCode(fee.feeCode(), fee.studentName());
        p.waitForPrice("100");
        p.price(entry.getValue());
        p.conversionNotes(fee.beforeConversion());
        p.convert();
        fee.afterConversion(entry.getValue());
      }
    }
    return new Data(a, b, c, day);
  }

  private DeservedFeeFiltersPage scoped(Data data) {
    var p = new DeservedFeeFiltersPage(driver, settings);
    p.open();
    var reads = new FilterReadObserver(driver, "DeservedFees");
    try {
      p.filters.show();
      p.filters.text("studentName", data.a.studentName());
      p.awaitExactCodes(data.codes());
    } finally {
      reads.attach();
    }
    return p;
  }

  private void explain(String id, String title, String data, List<String> steps, String expected) {
    String prerequisites =
        id.equals("IV03-FLT-CLOSED-POSITIVE")
            ? "فرع محدد وأحدث سنة مالية؛ إعداد احتساب رصيد الطالب على الرسوم مفعل في الفرع وفق Vuex؛ طالب مستقل ورسمان بقيمة 100 غير محولين. يسجل غياب الإعداد كاختلاف فرع دون تغييره."
            : id.startsWith("IV03-FLT-EDU-")
                ? "فرع محدد وأحدث سنة مالية؛ طالبان مستقلان ورسم 100 لكل طالب. المرحلة أو الصف أو الفصل مختلف حسب الحقل المختبر، مع أب مشترك عند اختبار القوائم التابعة."
                : "فرع محدد وأحدث سنة مالية؛ طالب QA مستقل وثلاث رسوم أصل كل منها 100 وبثلاثة تواريخ متتابعة. لا يوجد تحصيل.";
    var n =
        new CaseNarrative(
            id,
            title,
            "التحقق من صحة مجموعة النتائج ومن استبعاد البيانات غير المطابقة دون تغيير الرسوم.",
            prerequisites,
            data,
            steps,
            expected);
    org.testng.Reporter.getCurrentTestResult().setAttribute("edupro.runtimeNarrative", true);
    Allure.getLifecycle()
        .updateTestCase(t -> t.setName(n.id() + " — " + n.title()).setDescription(n.text()));
    Allure.addAttachment("شرح الفلتر والخطوات والمتوقع", n.text());
  }

  @DataProvider(name = "states")
  public Object[][] states() {
    return selectedCases("IV03-FLT-", Status.NEW, Status.PARTIAL, Status.FULL, Status.CLOSED);
  }

  private Object[][] selectedCases(String prefix, Object... values) {
    String selection = System.getProperty("edupro.caseIds", "");
    var ids = selection.isBlank() ? Set.<String>of() : Set.of(selection.split(","));
    var rows =
        Arrays.stream(values)
            .filter(value -> ids.isEmpty() || ids.contains(prefix + value))
            .map(value -> new Object[] {value})
            .toArray(Object[][]::new);
    if (rows.length == 0) throw new IllegalArgumentException("No selected cases for " + prefix);
    return rows;
  }

  @Test(
      groups = {"ui", "expanded", "filters"},
      dataProvider = "states")
  public void conversionStateFilters(Status state) {
    explain(
        "IV03-FLT-" + state,
        "فلتر حالة التحويل: " + state,
        "A جديد؛ B محول 40 ومتبقي 60؛ C محول 100 ومتبقي 0؛ لا يوجد رسم مغلق في هذه المجموعة.",
        List.of(
            "جهز ثلاث رسوم لنفس الطالب؛ حوّل B جزئيًا و C كليًا",
            "اعرض رسوم الطالب وتحقق من ظهور الثلاثة",
            "طبّق حالة التحويل المطلوبة",
            "قارن أكواد النتائج بالمجموعة المتوقعة"),
        "الجديد:A؛ الجزئي:B؛ الكامل:C؛ المغلق:لا تظهر أي من الرسوم الثلاثة المفتوحة.");
    var d = setup(true);
    var p = scoped(d);
    p.status(state);
    Set<String> expected =
        switch (state) {
          case NEW -> Set.of(d.a.feeCode());
          case PARTIAL -> Set.of(d.b.feeCode());
          case FULL -> Set.of(d.c.feeCode());
          case CLOSED -> Set.of();
          default -> throw new IllegalArgumentException();
        };
    p.awaitExactCodes(expected);
    Assert.assertEquals(p.visibleCodes(), expected);
    d.a.assertAmounts("0", false, 0);
    d.b.assertAmounts("40", false, 1);
    d.c.assertAmounts("100", true, 1);
  }

  @Test(groups = {"ui", "expanded", "filters"})
  public void allStatesRestoresThreeRecords() {
    explain(
        "IV03-FLT-ALL",
        "الكل يستعيد الرسوم بعد فلتر الحالة",
        "ثلاث رسوم للطالب بحالات مختلفة",
        List.of("اعرض الطالب وثلاث رسومه", "اختر الجزئي وتحقق من رسم واحد", "اختر الكل"),
        "تعود الأكواد الثلاثة دون فقد أو تغيير في مبالغها.");
    var d = setup(true);
    var p = scoped(d);
    p.status(Status.PARTIAL);
    p.awaitExactCodes(Set.of(d.b.feeCode()));
    p.status(Status.ALL);
    p.awaitExactCodes(d.codes());
    Assert.assertEquals(p.visibleCodes(), d.codes());
  }

  @Test(groups = {"ui", "expanded", "filters"})
  public void closedFilterIncludesClosedFeeAndExcludesOpenFee() {
    explain(
        "IV03-FLT-CLOSED-POSITIVE",
        "فلتر المغلق يعرض رسمًا أُغلق فعليًا ويستبعد المفتوح",
        "رسمان بقيمة 100 لنفس الطالب؛ إغلاق B من نموذج التعديل مع إبقاء A مفتوحًا.",
        List.of(
            "تحقق من ظهور الرسمين المفتوحين",
            "افتح B للتعديل وأغلقه واحفظه",
            "تحقق من isClosed في تفاصيل API",
            "اختر المغلق وقارن الأكواد",
            "اختر الكل"),
        "المغلق يعرض B وحده؛ الكل يعيد A وB؛ تبقى المبالغ 100 بلا تحويل أو فواتير مرتبطة. الحقل مرتبط بإعداد الفرع في المصدر.");
    var a = new FeeConversionFixture(fixtures, api, context);
    var b =
        new FeeConversionFixture(
            fixtures, api, context, a.studentRecord(), context.startDate().plusDays(3));
    var page = new DeservedFeeFiltersPage(driver, settings);
    page.open();
    page.filters.show();
    page.filters.text("studentName", a.studentName());
    page.awaitExactCodes(Set.of(a.feeCode(), b.feeCode()));
    a.assertClosed(false);
    b.assertClosed(false);
    var edit = new EduPro.System_Modules.Invoices.DeservedFeePage(driver, settings);
    edit.openExactFeeEdit(b.feeCode(), b.studentName());
    edit.waitForNotes(b.feeMarker());
    try {
      edit.closeFee(context.branchId());
    } catch (EduPro.Models.UnavailableUiOperation unavailable) {
      throw new org.testng.SkipException(unavailable.getMessage(), unavailable);
    }
    edit.save();
    b.assertClosed(true);
    page.open();
    page.filters.show();
    page.filters.text("studentName", a.studentName());
    page.status(Status.CLOSED);
    page.awaitExactCodes(Set.of(b.feeCode()));
    Assert.assertEquals(page.visibleCodes(), Set.of(b.feeCode()));
    page.status(Status.ALL);
    page.awaitExactCodes(Set.of(a.feeCode(), b.feeCode()));
    a.assertClosed(false);
    b.assertClosed(true);
    a.assertAmounts("0", false, 0);
    b.assertAmounts("0", false, 0);
  }

  @DataProvider(name = "ranges")
  public Object[][] ranges() {
    return selectedCases("IV03-FLT-DATE-", "from", "to", "exact");
  }

  @Test(
      groups = {"ui", "expanded", "filters"},
      dataProvider = "ranges")
  public void dateRangeIncludesBoundary(String mode) {
    explain(
        "IV03-FLT-DATE-" + mode,
        "حدود فلتر التاريخ: " + mode,
        "Aفي D؛ Bفي D+1؛ Cفي D+2؛ كلها في أحدث سنة مالية.",
        List.of(
            "اعرض رسوم الطالب الثلاثة",
            "اختر التاريخ من التقويم دون تعديل قيمة مخفية",
            "طبّق من D+1 أو إلى D+1 أو النطاق D+1إلىD+1",
            "قارن الأكواد واستبعاد الرسم خارج المدى"),
        "من:D+1 يشمل BوC؛ إلى:D+1 يشمل A وB؛ المدى المطابق يشمل Bفقط، مع شمول يوم الحد.");
    var d = setup(false);
    var p = scoped(d);
    LocalDate middle = d.firstDate.plusDays(1);
    if (!mode.equals("to")) p.filters.date("fromDate", middle);
    if (!mode.equals("from")) p.filters.date("toDate", middle);
    Set<String> expected =
        switch (mode) {
          case "from" -> Set.of(d.b.feeCode(), d.c.feeCode());
          case "to" -> Set.of(d.a.feeCode(), d.b.feeCode());
          default -> Set.of(d.b.feeCode());
        };
    p.awaitExactCodes(expected);
    Assert.assertEquals(p.visibleCodes(), expected);
  }

  @Test(groups = {"ui", "expanded", "filters"})
  public void transactionNumberSelectsOneFee() {
    explain(
        "IV03-FLT-CODE",
        "فلتر رقم الرسم مع الطالب",
        "ثلاثة أكواد مختلفة لنفس الطالب",
        List.of("اعرض رسوم الطالب", "اكتب كود الرسم Bفي فلتر رقم الحركة ونفذ البحث"),
        "يظهر Bفقط وتختفي AوCمن النتائج.");
    var d = setup(false);
    var p = scoped(d);
    p.filters.text("transactionNumber", d.b.feeCode());
    p.awaitExactCodes(Set.of(d.b.feeCode()));
    Assert.assertEquals(p.visibleCodes(), Set.of(d.b.feeCode()));
  }

  @Test(groups = {"ui", "expanded", "filters"})
  public void conflictingCodeAndDateReturnsNoRows() {
    explain(
        "IV03-FLT-COMBINE",
        "دمج كود وتاريخ غير متطابقين",
        "كود AبتاريخDونطاق يبدأD+1",
        List.of("اعرض الطالب", "اختر من تاريخD+1", "اكتب كود Aونفذ البحث"),
        "لا نتائج؛ تطبيق الفلاتر معًا بمنطق ANDلا يسرّب Aخارج المدى.");
    var d = setup(false);
    var p = scoped(d);
    p.filters.date("fromDate", d.firstDate.plusDays(1));
    p.filters.text("transactionNumber", d.a.feeCode());
    p.awaitExactCodes(Set.of());
    Assert.assertTrue(p.visibleCodes().isEmpty());
  }

  @Test(groups = {"ui", "expanded", "filters"})
  public void resetCodeRestoresStudentFees() {
    explain(
        "IV03-FLT-RESET",
        "مسح فلتر الرقم مع إبقاء الطالب",
        "ثلاث رسوم للطالب وكودB",
        List.of("اعرض الطالب وحدد كود B", "تحقق من ظهور Bفقط", "امسح فلتر رقم الحركة ونفذ البحث"),
        "تعود رسوم نفس الطالب الثلاثة ويبقى فلتر الطالب مطبقًا.");
    var d = setup(false);
    var p = scoped(d);
    p.filters.text("transactionNumber", d.b.feeCode());
    p.awaitExactCodes(Set.of(d.b.feeCode()));
    p.filters.text("transactionNumber", "");
    p.awaitExactCodes(d.codes());
    Assert.assertEquals(p.visibleCodes(), d.codes());
  }

  @Test(groups = {"ui", "expanded", "filters"})
  public void unknownStudentReturnsNoRows() {
    explain(
        "IV03-FLT-NONE",
        "طالب غير موجود لا يعرض رسوم غيره",
        "اسم بحث UUIDغير موجود",
        List.of(
            "تحقق من ظهور رسوم الطالب المملوك", "غيّر فلتر الطالب إلى اسم غير موجود ونفذ البحث"),
        "تختفي نتائج الطالب السابق ولا يظهر أي رسم.");
    var d = setup(false);
    var p = scoped(d);
    p.filters.text("studentName", "NOT_PRESENT_" + UUID.randomUUID().toString().replace("-", ""));
    p.awaitExactCodes(Set.of());
    Assert.assertTrue(p.visibleCodes().isEmpty());
  }

  @DataProvider(name = "education")
  public Object[][] education() {
    return selectedCases("IV03-FLT-EDU-", "stage", "row", "class");
  }

  @Test(
      groups = {"ui", "expanded", "filters"},
      dataProvider = "education")
  public void educationFilters(String field) {
    explain(
        "IV03-FLT-EDU-" + field,
        "فلتر الرسوم حسب "
            + switch (field) {
              case "stage" -> "المرحلة";
              case "row" -> "الصف";
              default -> "الفصل";
            },
        "طالبان ورسمان مستقلان. لاختبار الصف يتشارك الطالبان المرحلة، ولاختبار الفصل يتشاركان المرحلة والصف مع اختلاف الفصل.",
        List.of(
            "جهز الطالبين ورسمًا100لكل طالب",
            "افتح الرسوم وأظهر الفلاتر",
            "حدد المرحلة؛ ثم الصف إذا كان الفلتر المطلوب فصلًا",
            "تأكد من ظهور الرسمين تحت الأب المشترك قبل تطبيق الفلتر الفرعي",
            "حدد قيمة الفلتر الخاصة بالطالب Aوقارن الأكواد واستبعاد B"),
        "يظهر رسم Aفقط بعد تطبيق القيمة المميزة؛ لا تتغير مبالغ أو روابط أي رسم.");
    var first = new MasterFixtures(fixtures, context).prepare("Student", "fee-filter-a");
    var studentA = fixtures.createMaster("Students", "fee-filter-a", first.extras());
    var second = new MasterFixtures(fixtures, context).prepare("Student", "fee-filter-b");
    int stage = ((Number) first.extras().get("stageId")).intValue(),
        row = ((Number) first.extras().get("row")).intValue();
    if (!field.equals("stage")) {
      int otherRow =
          field.equals("class")
              ? row
              : fixtures
                  .read(fixtures.createMaster("Rows", "fee-filter-row", Map.of("stageId", stage)))
                  .path("id")
                  .asInt();
      var classroom =
          fixtures.createMaster(
              "Classrooms",
              "fee-filter-class",
              Map.of("stageId", stage, "row", otherRow, "studentsCount", 20));
      second.extras().put("stageId", stage);
      second.extras().put("row", otherRow);
      second.extras().put("classroomId", fixtures.read(classroom).path("id").asInt());
    }
    var studentB = fixtures.createMaster("Students", "fee-filter-b", second.extras());
    var a =
        new FeeConversionFixture(fixtures, api, context, studentA, context.startDate().plusDays(2));
    var b =
        new FeeConversionFixture(fixtures, api, context, studentB, context.startDate().plusDays(2));
    var page = new DeservedFeeFiltersPage(driver, settings);
    page.open();
    page.filters.show();
    page.filters.choice("stage", first.ui().choices().get("stage"));
    if (!field.equals("stage")) page.awaitExactCodes(Set.of(a.feeCode(), b.feeCode()));
    if (!field.equals("stage")) page.filters.choice("row", first.ui().choices().get("row"));
    if (field.equals("class")) {
      page.awaitExactCodes(Set.of(a.feeCode(), b.feeCode()));
      page.filters.choice("class", first.ui().choices().get("classRoom"));
    }
    page.awaitExactCodes(Set.of(a.feeCode()));
    Assert.assertEquals(page.visibleCodes(), Set.of(a.feeCode()));
    a.assertAmounts("0", false, 0);
    b.assertAmounts("0", false, 0);
  }
}
