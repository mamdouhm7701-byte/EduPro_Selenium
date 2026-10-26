package EduPro.System_Modules.Stores;

import EduPro.System_Modules.StockDocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class AdditionOrderPage extends StockDocumentPage {
  public AdditionOrderPage(WebDriver driver, Settings settings) {
    super(driver, settings, "orders/", "addition-order/new", "addition-order/edit/{id}");
  }
}
