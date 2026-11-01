package TestSupport;

import EduPro.System_Modules.MasterPage;
import java.lang.reflect.Method;
import java.util.*;
import org.testng.Assert;
import org.testng.annotations.*;

/** Providers are sequential: only different class instances run in parallel. */
public abstract class ExpandedMasterScenarios extends MasterScenarioTest {
  protected abstract String module();

  @DataProvider(name = "coverage")
  public Object[][] coverage(Method method) throws Exception {
    try (var input =
        getClass().getClassLoader().getResourceAsStream("expanded-master-cases.json")) {
      if (input == null) throw new IllegalStateException("Missing coverage catalog");
      var root = ApiSession.JSON.readTree(input);
      var cases = new ArrayList<Object[]>();
      String selection = System.getProperty("edupro.caseIds", "");
      var ids = selection.isBlank() ? Set.<String>of() : Set.of(selection.split(","));
      for (var c : root)
        if (c.path("module").asText().equals(module())
            && c.path("operation").asText().equals(method.getName()))
          if (ids.isEmpty() || ids.contains(c.path("id").asText()))
            cases.add(new Object[] {ApiSession.JSON.treeToValue(c, CoverageCase.class)});
      if (cases.isEmpty())
        throw new IllegalStateException("No cases for " + module() + "/" + method.getName());
      return cases.toArray(Object[][]::new);
    }
  }

  protected MasterPage page(CoverageCase c) throws Exception {
    return (MasterPage)
        Class.forName("EduPro.System_Modules." + c.module() + "." + c.kind() + "Page")
            .getConstructor(org.openqa.selenium.WebDriver.class, EduPro.Utilities.Settings.class)
            .newInstance(driver, settings);
  }

  private OwnedRecord existing(CoverageCase c, String purpose) {
    var data = new MasterFixtures(fixtures, context).prepare(c.kind(), purpose);
    return fixtures.createMaster(c.endpoint(), purpose, data.extras());
  }

  @Test(
      groups = {"ui", "expanded"},
      dataProvider = "coverage")
  public void cancelEdit(CoverageCase c) throws Exception {
    var record = existing(c, "cancel-edit");
    var before = fixtures.read(record).deepCopy();
    var p = page(c);
    p.open();
    p.beginEdit(record.name());
    p.fill(EduPro.Models.MasterData.named(record.name() + "_EDIT"));
    p.closeWithoutSaving();
    p.open();
    Assert.assertEquals(
        fixtures.read(record).path("arabicName"),
        before.path("arabicName"),
        "Cancelled edit changed Arabic name");
    Assert.assertEquals(
        fixtures.read(record).path("englishName"),
        before.path("englishName"),
        "Cancelled edit changed English name");
    Assert.assertTrue(p.waitForExact(record.name()), "Original record must survive discarded edit");
  }

  @Test(
      groups = {"ui", "expanded"},
      dataProvider = "coverage")
  public void cancelDelete(CoverageCase c) throws Exception {
    var record = existing(c, "cancel-delete");
    var before = fixtures.read(record).deepCopy();
    var p = page(c);
    p.open();
    p.cancelDelete(record.name());
    p.open();
    Assert.assertEquals(
        fixtures.read(record).path("id"), before.path("id"), "Cancel must keep same record");
    Assert.assertEquals(
        fixtures.read(record).path("arabicName"),
        before.path("arabicName"),
        "Cancel must keep data");
    Assert.assertTrue(p.waitForExact(record.name()), "Cancelled deletion must keep list entry");
  }

  @Test(
      groups = {"ui", "expanded"},
      dataProvider = "coverage")
  public void isolatedEdit(CoverageCase c) throws Exception {
    var first = existing(c, "isolation-A");
    var other = existing(c, "isolation-B");
    var otherBefore = fixtures.read(other).deepCopy();
    var p = page(c);
    String changed = first.name() + "_EDIT";
    p.open();
    p.beginEdit(first.name());
    var observer = new SaveObserver(driver);
    observer.watch(fixtures.saveIdentity(first));
    p.fill(EduPro.Models.MasterData.named(changed));
    p.save();
    observer.awaitSuccessfulResponse();
    Assert.assertEquals(
        fixtures.read(first).path("arabicName").asText(), changed, "Intended record updated");
    Assert.assertEquals(
        fixtures.read(other).path("arabicName"),
        otherBefore.path("arabicName"),
        "Unrelated Arabic name unchanged");
    Assert.assertEquals(
        fixtures.read(other).path("englishName"),
        otherBefore.path("englishName"),
        "Unrelated English name unchanged");
    p.open();
    Assert.assertTrue(p.waitForExact(changed));
    Assert.assertTrue(p.waitForExact(other.name()));
  }

  @Test(
      groups = {"ui", "expanded", "filters"},
      dataProvider = "coverage")
  public void searchReset(CoverageCase c) throws Exception {
    var record = existing(c, "search-reset");
    var p = page(c);
    p.open();
    var reads = new FilterReadObserver(driver, c.endpoint());
    try {
      p.searchAndExpectEmpty("NOT_PRESENT_" + UUID.randomUUID().toString().replace("-", ""));
      p.resetSearch();
      // Observe the reset result without issuing another search that could hide a broken reset.
      p.awaitNamesVisible(Set.of(record.name()));
      Assert.assertTrue(
          p.containsExact(record.name()), "Reset search must restore the owned record");
      Assert.assertFalse(
          fixtures.read(record).isNull(), "Search must not modify persisted records");
    } finally {
      reads.attach();
    }
  }

  @Test(
      groups = {"ui", "expanded", "filters"},
      dataProvider = "coverage")
  public void positiveSearch(CoverageCase c) throws Exception {
    var first = existing(c, "filter-a");
    var second = existing(c, "filter-b");
    var p = page(c);
    p.open();
    p.filterName(first.name());
    p.awaitNameVisibility(first.name(), second.name());
    Assert.assertTrue(p.containsExact(first.name()), "Matching owned record must be visible");
    Assert.assertFalse(p.containsExact(second.name()), "Nonmatching owned record must be excluded");
    Assert.assertFalse(
        fixtures.read(second).isNull(), "Filtering must not delete or change the excluded record");
  }

  @Test(
      groups = {"ui", "expanded", "validation"},
      dataProvider = "coverage")
  public void required(CoverageCase c) throws Exception {
    rejectInvalid(c, "");
  }

  @Test(
      groups = {"ui", "expanded", "validation"},
      dataProvider = "coverage")
  public void whitespace(CoverageCase c) throws Exception {
    rejectInvalid(c, "   ");
  }

  private void rejectInvalid(CoverageCase c, String invalid) throws Exception {
    // Keep a valid independent identity if the tested Arabic name is blank.
    var record =
        fixtures.reserve(
            c.endpoint(),
            "invalid-field",
            c.field().equals("arabicName") ? "englishName" : "arabicName");
    var data = new MasterFixtures(fixtures, context).prepare(c.kind(), record.name());
    var p = page(c);
    p.open();
    p.beginAdd();
    p.fill(data.ui());
    p.fieldValue(c.field(), invalid);
    io.qameta.allure.Allure.addAttachment(
        "القيمة الفعلية قبل محاولة الحفظ",
        c.field() + " = [" + p.fieldValue(c.field()) + "]؛ المدخل المطلوب=[" + invalid + "]");
    Assert.assertTrue(
        p.fieldValue(c.field()).isBlank(),
        "Cannot exercise blank-field validation: the UI retained or normalized "
            + c.field()
            + " to ["
            + p.fieldValue(c.field())
            + "] after blur");
    var observer = new SaveObserver(driver);
    observer.watch(fixtures.saveIdentity(record));
    fixtures.retainUncertainSave(record);
    try {
      p.submitForValidation();
      io.qameta.allure.Allure.addAttachment(
          "Save observer after validation click", observer.diagnostics());
      java.util.List<String> messages;
      try {
        messages = p.validationMessages(c.field());
      } catch (org.openqa.selenium.TimeoutException noFeedback) {
        var persisted = fixtures.read(record);
        io.qameta.allure.Allure.addAttachment(
            "حسم الحفظ بعد غياب رسالة التحقق",
            "السجل محفوظ="
                + !persisted.isNull()
                + "؛ استجابة طلب الحفظ المملوك="
                + observer.ownedResponseStatus());
        Assert.assertTrue(
            persisted.isNull(),
            "حُفظ سجل غير صحيح رغم ترك الحقل المطلوب فارغًا؛ راجع السجل المملوك في الدليل.");
        int status = observer.ownedResponseStatus();
        if (status == 400 || status == 422)
          throw new AssertionError(
              "رُفض طلب حفظ السجل المملوك برمز HTTP "
                  + status
                  + " ولم يُحفظ السجل، لكن لم يظهر الحقل بحالة خطأ مرئية ولا رسالة تحقق.",
              noFeedback);
        io.qameta.allure.Allure.addAttachment(
            "Validation observer final state", observer.diagnostics());
        throw new org.openqa.selenium.TimeoutException(
            "Validation outcome is inconclusive for "
                + c.id()
                + ": no target-field error, relevant message, or owned rejection was observed. Record absence alone is not a pass. Inspect save-click events and screenshot.",
            noFeedback);
      }
      observer.awaitUnwritten(settings.timeout());
      io.qameta.allure.Allure.addAttachment(
          "Validation observer final state", observer.diagnostics());
      var saved = fixtures.read(record);
      if (!saved.isNull())
        io.qameta.allure.Allure.addAttachment(
            "دليل السجل الذي حُفظ رغم المدخل غير الصحيح", saved.toPrettyString());
      Assert.assertTrue(
          saved.isNull(),
          "Invalid record was persisted despite required-field rule; inspect actual UI value and saved record evidence");
      boolean invalidField = p.hasInvalidField(c.field());
      io.qameta.allure.Allure.addAttachment(
          "دليل رفض المدخل وفق سلوك البرنامج",
          "السجل غير محفوظ؛ الحقل المحدد بحالة خطأ="
              + invalidField
              + "؛ الرسائل المرئية="
              + messages);
      Assert.assertTrue(
          invalidField || !messages.isEmpty(),
          "يجب منع الحفظ مع تمييز الحقل بحالة خطأ أو إظهار رسالة تحقق؛ الرسالة النصية ليست شرطًا عند ظهور الحقل بالأحمر.");
    } finally {
      if (observer.definitelyUnwritten()) fixtures.releaseUnwritten(record);
      else fixtures.retainUnresolvedWrites(record);
    }
  }
}
