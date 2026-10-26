package EduPro.System_Modules.GeneralCodes;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for الخزن; common list/form behavior lives in focused components. */
public class SafePage extends MasterPage {
  public SafePage(WebDriver driver, Settings settings) {
    super(driver, settings, "safes");
  }
}
