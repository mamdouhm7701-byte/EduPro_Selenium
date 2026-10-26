package EduPro.System_Modules.Inventory;

import EduPro.System_Modules.StockDocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class StocktakingPage extends StockDocumentPage {
  public StocktakingPage(WebDriver driver, Settings settings) {
    super(driver, settings, "inventory/", "inventory/new", "inventory/edit/{id}");
  }
}
