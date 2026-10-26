package EduPro.Tests.EmployeeMovements;

import EduPro.System_Modules.EmployeeMovements.PayrollOverviewPage;
import TestSupport.BaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Feature("احتساب الرواتب ومسير الرواتب — فحص العرض فقط")
public class PayrollOverviewTest extends BaseTest {
  @Test(
      groups = {"ui", "expanded", "filters"},
      description = "بحث بلا نتائج ثم استعادة مسير الرواتب دون تغيير أو احتساب")
  public void payrollSearchResetPreservesResults() {
    var view = new PayrollOverviewPage(driver, settings);
    view.openResults();
    var page = new EduPro.System_Modules.FilteredListPage(driver, settings, "salary/");
    var saved = new TestSupport.ApiSession(driver, settings, context).list("CalculateSaleries");
    if (saved.isEmpty())
      throw new org.testng.SkipException(
          "الاستعراض وقراءة الخدمة لا يحتويان نتائج مسير في هذا السياق؛ يلزم تجهيز مسير QAللحالة");
    new org.openqa.selenium.support.ui.WebDriverWait(driver, settings.timeout())
        .until(d -> !page.visibleCodes().isEmpty());
    var before = page.visibleCodes();
    var search = new EduPro.Components.RecordList(driver, settings);
    search.applySearch("NOT_PRESENT_" + java.util.UUID.randomUUID().toString().replace("-", ""));
    page.awaitExactCodes(java.util.Set.of());
    search.applySearch("");
    page.awaitExactCodes(before);
    Assert.assertEquals(page.visibleCodes(), before);
  }

  @Test(
      groups = "ui",
      description = "عرض نطاق الموظف والفترة في شاشة احتساب الرواتب؛ لا ينفذ احتسابًا جماعيًا")
  public void calculationExposesEmployeeAndPeriodScopes() {
    var page = new PayrollOverviewPage(driver, settings);
    page.openCalculation();
    Assert.assertTrue(page.hasEmployeeScope());
    Assert.assertTrue(page.hasPeriodScope());
  }

  @Test(groups = "ui", description = "عرض أعمدة نتائج مسير الرواتب دون تعديل سجلات الموظفين")
  public void payrollResultsExposeEmployeeAndSalaryColumns() {
    var page = new PayrollOverviewPage(driver, settings);
    page.openResults();
    Assert.assertTrue(
        page.columns().contains("اسم الموظف"), "Employee identity column is required");
    io.qameta.allure.Allure.addAttachment("أعمدة المسير المعروضة", page.columns());
    Assert.assertTrue(
        page.hasSalaryColumn(), "The semantic salary column must have a visible label");
  }
}
