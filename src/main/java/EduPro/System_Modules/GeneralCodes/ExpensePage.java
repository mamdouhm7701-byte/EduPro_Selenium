package EduPro.System_Modules.GeneralCodes;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for المصروفات; common list/form behavior lives in focused components. */
public class ExpensePage extends MasterPage {
  public ExpensePage(WebDriver driver, Settings settings) {
    super(driver, settings, "expense");
  }
}
