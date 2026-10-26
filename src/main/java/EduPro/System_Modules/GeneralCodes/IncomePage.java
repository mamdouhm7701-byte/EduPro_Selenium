package EduPro.System_Modules.GeneralCodes;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for الإيرادات; common list/form behavior lives in focused components. */
public class IncomePage extends MasterPage {
  public IncomePage(WebDriver driver, Settings settings) {
    super(driver, settings, "income");
  }
}
