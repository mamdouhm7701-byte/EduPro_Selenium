package EduPro.System_Modules;

import EduPro.Components.StockLines;
import EduPro.Models.DocumentData;
import EduPro.Models.UnavailableUiOperation;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public abstract class StockDocumentPage extends DocumentPage {
  protected StockDocumentPage(
      WebDriver driver, Settings settings, String list, String create, String edit) {
    super(driver, settings, list, create, edit);
  }

  @Override
  public void fill(DocumentData data) {
    if ((driver.getCurrentUrl().contains("shortage-adjustment/new")
            || driver.getCurrentUrl().contains("overflow-adjustment/new"))
        && !actions.waits.visible(
            org.openqa.selenium.By.cssSelector("input#filterCode,input[placeholder*='بحث']")))
      throw new UnavailableUiOperation(
          "شاشة تسوية العجز/الفائض لا تعرض إدخال بنود يدويًا؛ تعتمد على محضر الجرد. حالة CRUD اليدوية غير متاحة بهذه الواجهة.");
    super.fill(data);
    if (data.stockLine() != null) new StockLines(driver, settings).add(data.stockLine());
  }

  @Override
  public String value(String field) {
    return field.equals("quantity")
        ? new StockLines(driver, settings).quantity(false)
        : super.value(field);
  }

  @Override
  public void value(String field, String value) {
    if (field.equals("quantity")) new StockLines(driver, settings).quantity(false, value);
    else super.value(field, value);
  }
}
