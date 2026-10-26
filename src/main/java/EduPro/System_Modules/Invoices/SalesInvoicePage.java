package EduPro.System_Modules.Invoices;

import EduPro.System_Modules.ServiceInvoicePage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class SalesInvoicePage extends ServiceInvoicePage {
  public SalesInvoicePage(WebDriver driver, Settings settings) {
    super(driver, settings, "invoices", "sales/new", "sales/editSales/{id}");
  }
}
