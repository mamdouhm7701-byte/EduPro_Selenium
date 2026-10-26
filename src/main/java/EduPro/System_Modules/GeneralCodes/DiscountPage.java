package EduPro.System_Modules.GeneralCodes;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for أنواع الخصومات; common list/form behavior lives in focused components. */
public class DiscountPage extends MasterPage {
  public DiscountPage(WebDriver driver, Settings settings) {
    super(driver, settings, "discounts");
  }
}
