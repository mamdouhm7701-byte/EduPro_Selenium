package EduPro.System_Modules.Inventory;

import EduPro.System_Modules.StockDocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class OverflowAdjustmentPage extends StockDocumentPage {
  public OverflowAdjustmentPage(WebDriver driver, Settings settings) {
    super(
        driver,
        settings,
        "overflow-adjustment/",
        "overflow-adjustment/new",
        "overflow-adjustment/edit/{id}");
  }
}
