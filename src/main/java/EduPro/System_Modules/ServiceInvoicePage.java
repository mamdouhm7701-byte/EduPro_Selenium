package EduPro.System_Modules;

import EduPro.Components.ServiceLines;
import EduPro.Models.DocumentData;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public abstract class ServiceInvoicePage extends DocumentPage {
  protected ServiceInvoicePage(
      WebDriver driver, Settings settings, String list, String create, String edit) {
    super(driver, settings, list, create, edit);
  }

  @Override
  public void fill(DocumentData data) {
    super.fill(data);
    if (data.service() != null) new ServiceLines(driver, settings).choose(data.service());
    // Deferred invoices avoid gateway/payment actions while preserving the document's value.
    By credit = By.xpath("//label[.//input[@type='radio' and @value='credit']]");
    if (actions.waits.visible(credit)) actions.click(credit);
  }
}
