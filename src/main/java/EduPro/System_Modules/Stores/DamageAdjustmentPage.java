package EduPro.System_Modules.Stores;

import EduPro.System_Modules.StockDocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class DamageAdjustmentPage extends StockDocumentPage {
  public DamageAdjustmentPage(WebDriver driver, Settings settings) {
    super(
        driver,
        settings,
        "damage-adjustment/",
        "damage-adjustment/new",
        "damage-adjustment/edit/{id}");
  }
}
