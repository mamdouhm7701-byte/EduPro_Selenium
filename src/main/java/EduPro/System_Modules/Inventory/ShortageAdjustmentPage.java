package EduPro.System_Modules.Inventory;

import EduPro.System_Modules.StockDocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class ShortageAdjustmentPage extends StockDocumentPage {
  public ShortageAdjustmentPage(WebDriver driver, Settings settings) {
    super(
        driver,
        settings,
        "shortage-adjustment/",
        "shortage-adjustment/new",
        "shortage-adjustment/edit/{id}");
  }
}
