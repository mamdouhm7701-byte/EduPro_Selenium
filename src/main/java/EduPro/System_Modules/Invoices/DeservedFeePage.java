package EduPro.System_Modules.Invoices;

import EduPro.Components.ServiceLines;
import EduPro.Models.DocumentData;
import EduPro.System_Modules.ServiceInvoicePage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class DeservedFeePage extends ServiceInvoicePage {
  public DeservedFeePage(WebDriver driver, Settings settings) {
    super(driver, settings, "deservedFees/", "deservedFees/new", "deservedFees/edit/{id}");
  }

  @Override
  public void fill(DocumentData data) {
    super.fill(data);
    notes(data.notes());
  }

  @Override
  public void notes(String value) {
    new ServiceLines(driver, settings).notes(value);
  }

  @Override
  public String readNotes() {
    return new ServiceLines(driver, settings).notes();
  }

  @io.qameta.allure.Step("إغلاق الرسم الموجود من نموذج التعديل")
  public void closeFee(int expectedBranchId) {
    // Vuex app/currentBranch is defined by the inspected store module (app-sources/64).
    Object state = EduPro.Utilities.BrowserScript.execute(driver, "active-branch-fee-setting.js");
    if (!(state instanceof java.util.Map<?, ?> branch)
        || !(branch.get("id") instanceof Number id)
        || id.intValue() != expectedBranchId
        || !(branch.get("enabled") instanceof Boolean))
      throw new IllegalStateException("Cannot verify the active branch fee-balance setting");
    if (Boolean.FALSE.equals(branch.get("enabled")))
      throw new EduPro.Models.UnavailableUiOperation(
          "إغلاق الرسوم غير متاح: إعداد احتساب رصيد الطالب على الرسوم معطل في الفرع الحالي بحسب Vuex.");
    // Edit.vue renders opening then closing groups with the same label for='opening'.
    // Both groups are conditional on isStudentBalanceBasedOnFeesActivated.
    var toggles =
        driver.findElements(By.xpath("//label[@for='opening']/..//input[@type='checkbox']"));
    if (toggles.size() != 2)
      throw new IllegalStateException(
          "Fee closing control is missing despite enabled branch setting");
    var closed = toggles.get(1);
    if (!closed.isEnabled())
      throw new IllegalStateException("Existing unconverted fee must permit closing");
    // The BootstrapVue checkbox has an empty sibling label with no clickable box.
    // Send a native Space key to its enabled input, as a keyboard user would.
    if (!closed.isSelected()) closed.sendKeys(Keys.SPACE);
    actions.waits.until.until(d -> closed.isSelected());
  }

  @io.qameta.allure.Step("فتح تعديل الرسم المحدد بكوده دون خلط رسوم الطالب")
  public void openExactFeeEdit(String code, String student) {
    var list = new EduPro.System_Modules.FilteredListPage(driver, settings, "deservedFees/");
    list.open();
    list.filters.show();
    list.filters.text("studentName", student);
    list.filters.text("transactionNumber", code);
    list.awaitExactCodes(java.util.Set.of(code));
    String row =
        "//tbody/tr[td[normalize-space(.)=" + EduPro.Bots.ElementActions.xpathLiteral(code) + "]]";
    actions.click(
        By.xpath(
            row + "//*[name()='svg' and contains(@class,'feather-edit')]/ancestor::button[1]"));
    actions.waits.visibleElement(By.cssSelector(".service-feature input[type='text']"));
  }
}
