package EduPro.System_Modules.Stores;

import EduPro.System_Modules.StockDocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class ExchangeOrderPage extends StockDocumentPage {
  public ExchangeOrderPage(WebDriver driver, Settings settings) {
    super(driver, settings, "orders/", "exchange-order/new", "exchange-order/edit/{id}");
  }
}
