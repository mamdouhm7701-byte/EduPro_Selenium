package EduPro.System_Modules.GeneralCodes;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for السائقون; common list/form behavior lives in focused components. */
public class DriverPage extends MasterPage {
  public DriverPage(WebDriver driver, Settings settings) {
    super(driver, settings, "drivers");
  }
}
