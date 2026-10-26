package EduPro.System_Modules.GeneralCodes;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for الموردون; common list/form behavior lives in focused components. */
public class SupplierPage extends MasterPage {
  public SupplierPage(WebDriver driver, Settings settings) {
    super(driver, settings, "suppliers");
  }
}
