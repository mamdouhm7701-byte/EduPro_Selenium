package EduPro.System_Modules.Invoices;

import EduPro.Components.ServiceLines;
import EduPro.Models.DocumentData;
import EduPro.System_Modules.ServiceInvoicePage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class ReturnInvoicePage extends ServiceInvoicePage {
  public ReturnInvoicePage(WebDriver driver, Settings settings) {
    super(driver, settings, "invoices", "return/new", "return/edit/{id}");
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
}
