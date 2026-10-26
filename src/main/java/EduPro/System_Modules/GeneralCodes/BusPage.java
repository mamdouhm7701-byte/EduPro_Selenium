package EduPro.System_Modules.GeneralCodes;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for الباصات; common list/form behavior lives in focused components. */
public class BusPage extends MasterPage {
  public BusPage(WebDriver driver, Settings settings) {
    super(driver, settings, "buses");
  }
}
