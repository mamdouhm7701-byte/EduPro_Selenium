package EduPro.System_Modules.GeneralCodes;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for المناطق; common list/form behavior lives in focused components. */
public class AreaPage extends MasterPage {
  public AreaPage(WebDriver driver, Settings settings) {
    super(driver, settings, "areas");
  }
}
