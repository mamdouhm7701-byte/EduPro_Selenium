package EduPro.System_Modules.GeneralCodes;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for البنوك; common list/form behavior lives in focused components. */
public class BankPage extends MasterPage {
  public BankPage(WebDriver driver, Settings settings) {
    super(driver, settings, "banks");
  }
}
