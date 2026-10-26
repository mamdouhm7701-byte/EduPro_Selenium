package EduPro.System_Modules.Purchases;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for قائمة المخازن; common list/form behavior lives in focused components. */
public class WarehousePage extends MasterPage {
  public WarehousePage(WebDriver driver, Settings settings) {
    super(driver, settings, "warehouses");
  }
}
