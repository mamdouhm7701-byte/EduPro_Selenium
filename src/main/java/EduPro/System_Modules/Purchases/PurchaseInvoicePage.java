package EduPro.System_Modules.Purchases;

import EduPro.System_Modules.StockDocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class PurchaseInvoicePage extends StockDocumentPage {
  public PurchaseInvoicePage(WebDriver driver, Settings settings) {
    super(driver, settings, "purch-invoice-list", "purch-invoice/new", "purch-invoice/edit/{id}");
  }
}
