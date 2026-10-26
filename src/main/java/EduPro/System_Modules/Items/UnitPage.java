package EduPro.System_Modules.Items;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for الوحدات; common list/form behavior lives in focused components. */
public class UnitPage extends MasterPage {
  public UnitPage(WebDriver driver, Settings settings) {
    super(driver, settings, "units");
  }
}
