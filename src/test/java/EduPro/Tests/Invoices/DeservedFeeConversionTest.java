package EduPro.Tests.Invoices;

import EduPro.System_Modules.Invoices.DeservedFeeConversionPage;
import TestSupport.*;
import java.util.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Conversion is a business operation, distinct from payment collection and fee CRUD. */
public class DeservedFeeConversionTest extends MasterScenarioTest {
  private FeeConversionFixture setup() {
    return new FeeConversionFixture(fixtures, api, context);
  }

  @Test(
      groups = {"ui", "fee-conversion"},
      description = "رسوم مستحقة — جديدة في الاستعراض قبل أي تحويل")
  public void newFeeHasNoInvoiceAndFullRemaining() {
    var f = setup();
    var page = new DeservedFeeConversionPage(driver, settings);
    f.assertAmounts("0", false, 0);
    verifyOverview(page, f, "100", "0", "100", "جديد");
  }

  @Test(
      groups = {"ui", "fee-conversion"},
      description = "رسوم مستحقة — تحويل جزئي40 من100 وحالة الاستعراض")
  public void partiallyConvertFeeToSales() {
    var f = setup();
    var page = new DeservedFeeConversionPage(driver, settings);
    convert(f, page, "40");
    f.assertAmounts("40", false, 1);
    verifyOverview(page, f, "100", "40", "60", "جزئ");
  }

  @Test(
      groups = {"ui", "fee-conversion"},
      description = "رسوم مستحقة — تحويل كلي100 إلى مبيعات وحالة الاستعراض")
  public void fullyConvertFeeToSales() {
    var f = setup();
    var page = new DeservedFeeConversionPage(driver, settings);
    convert(f, page, "100");
    f.assertAmounts("100", true, 1);
    verifyOverview(page, f, "100", "100", "0", "كامل");
    Assert.assertFalse(
        page.canConvert(f.studentName()), "Full conversion must not offer another conversion");
  }

  @Test(
      groups = {"ui", "fee-conversion"},
      description = "رسوم مستحقة — استكمال المتبقي60 بعد تحويل40 دون تكرار100")
  public void completeRemainingAfterPartialConversion() {
    var f = setup();
    var page = new DeservedFeeConversionPage(driver, settings);
    convert(f, page, "40");
    f.assertAmounts("40", false, 1);
    page.openConversion(f.studentName());
    page.waitForPrice("60");
    page.conversionNotes(f.beforeConversion());
    page.convert();
    f.afterConversion("60");
    f.assertAmounts("100", true, 2);
    verifyOverview(page, f, "100", "100", "0", "كامل");
    Assert.assertFalse(
        page.canConvert(f.studentName()),
        "Completed installments must not offer another conversion");
  }

  private void convert(FeeConversionFixture f, DeservedFeeConversionPage page, String amount) {
    page.openConversion(f.studentName());
    page.waitForPrice("100");
    page.price(amount);
    page.conversionNotes(f.beforeConversion());
    page.convert();
    f.afterConversion(amount);
  }

  private void verifyOverview(
      DeservedFeeConversionPage page,
      FeeConversionFixture f,
      String net,
      String converted,
      String remaining,
      String status) {
    var row = page.readOverview(f.studentName());
    Assert.assertEquals(
        row.net().compareTo(new java.math.BigDecimal(net)), 0, "Fee net in overview");
    Assert.assertEquals(
        row.converted().compareTo(new java.math.BigDecimal(converted)), 0, "Converted in overview");
    Assert.assertEquals(
        row.remaining().compareTo(new java.math.BigDecimal(remaining)), 0, "Remaining in overview");
    Assert.assertTrue(row.status().contains(status), "Fee status: " + row.status());
  }

  @Test(
      groups = {"ui", "fee-conversion", "fixture-recovery-check"},
      description = "استرجاع فاتورة التحويل الثانية بعلامتها قبل تسجيل معرفها")
  public void recoverUncapturedSecondInvoice() {
    var f = setup();
    var page = new DeservedFeeConversionPage(driver, settings);
    convert(f, page, "40");
    page.openConversion(f.studentName());
    page.waitForPrice("60");
    page.conversionNotes(f.beforeConversion());
    page.convert();
    // Deliberately omit the normal response/link-id capture path.
    f.recoverUncapturedInvoice("60");
    f.assertAmounts("100", true, 2);
  }

  @Test(
      groups = {"ui", "fee-conversion", "expanded"},
      description = "إلغاء تحويل رسم جديد بعد إدخال40 يبقيه جديدًا ومتبقيه100")
  public void cancelInitialConversion() {
    var f = setup();
    var p = new DeservedFeeConversionPage(driver, settings);
    p.openConversion(f.studentName());
    p.waitForPrice("100");
    p.price("40");
    verifyOverview(p, f, "100", "0", "100", "جديد");
    f.assertAmounts("0", false, 0);
  }

  @Test(
      groups = {"ui", "fee-conversion", "expanded"},
      description = "إلغاء التحويل الثاني لا يزيد المحول بعد أول40")
  public void cancelConversionOfRemaining() {
    var f = setup();
    var p = new DeservedFeeConversionPage(driver, settings);
    convert(f, p, "40");
    p.openConversion(f.studentName());
    p.waitForPrice("60");
    p.price("50");
    verifyOverview(p, f, "100", "40", "60", "جزئ");
    f.assertAmounts("40", false, 1);
  }

  @Test(
      groups = {"ui", "fee-conversion", "expanded"},
      description = "تحويل25ثم25 يظل جزئيًا بمجموع50ومتبقي50")
  public void twoPartialInvoicesRemainPartial() {
    var f = setup();
    var p = new DeservedFeeConversionPage(driver, settings);
    convert(f, p, "25");
    p.openConversion(f.studentName());
    p.waitForPrice("75");
    p.price("25");
    p.conversionNotes(f.beforeConversion());
    p.convert();
    f.afterConversion("25");
    f.assertAmounts("50", false, 2);
    verifyOverview(p, f, "100", "50", "50", "جزئ");
  }

  @Test(
      groups = {"ui", "fee-conversion", "expanded"},
      description = "ثلاث دفعات تحويل25ثم25ثم50تنهي الرسم دون تكرار أو فقد مبالغ")
  public void threeConversionsBalanceExactly() {
    var f = setup();
    var p = new DeservedFeeConversionPage(driver, settings);
    convert(f, p, "25");
    for (String amount : List.of("25", "50")) {
      p.openConversion(f.studentName());
      p.waitForPrice(amount.equals("25") ? "75" : "50");
      p.price(amount);
      p.conversionNotes(f.beforeConversion());
      p.convert();
      f.afterConversion(amount);
    }
    f.assertAmounts("100", true, 3);
    verifyOverview(p, f, "100", "100", "0", "كامل");
    Assert.assertFalse(
        p.canConvert(f.studentName()), "Completed installments must not offer another conversion");
  }

  @org.testng.annotations.DataProvider(name = "invalidConversion")
  public Object[][] invalidConversion() {
    return new Object[][] {{"0"}, {"-1"}, {"101"}};
  }

  @Test(
      groups = {"ui", "fee-conversion", "expanded", "validation"},
      dataProvider = "invalidConversion",
      description = "رفض تحويل صفر أو سالب أو أكبر من أصل الرسم100")
  public void rejectInvalidInitialAmount(String amount) {
    var f = setup();
    var p = new DeservedFeeConversionPage(driver, settings);
    p.openConversion(f.studentName());
    p.waitForPrice("100");
    p.price(amount);
    var identity = f.beforeConversion();
    p.conversionNotes(identity);
    var observer = watchConversion(identity);
    var message = p.rejectedConversion();
    Assert.assertFalse(message.isBlank(), "The user must see why conversion is refused");
    f.releaseRejectedConversion(observer.definitelyUnwritten());
    f.assertAmounts("0", false, 0);
    verifyOverview(p, f, "100", "0", "100", "جديد");
  }

  @Test(
      groups = {"ui", "fee-conversion", "expanded", "validation"},
      description = "رفض61بعد تحويل40لأن المتبقي60فقط")
  public void rejectMoreThanRemaining() {
    var f = setup();
    var p = new DeservedFeeConversionPage(driver, settings);
    convert(f, p, "40");
    p.openConversion(f.studentName());
    p.waitForPrice("60");
    p.price("61");
    var identity = f.beforeConversion();
    p.conversionNotes(identity);
    var observer = watchConversion(identity);
    Assert.assertFalse(p.rejectedConversion().isBlank());
    f.releaseRejectedConversion(observer.definitelyUnwritten());
    f.assertAmounts("40", false, 1);
    verifyOverview(p, f, "100", "40", "60", "جزئ");
  }

  private SaveObserver watchConversion(String identity) {
    var observer = new SaveObserver(driver);
    observer.watch(
        Map.of(
            "endpoint",
            "DeservedFees/ConvertToSales",
            "field",
            "/invoiceLines/0/notes",
            "exact",
            identity));
    return observer;
  }
}
