package EduPro.System_Modules.HumanResources;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for الحالة الاجتماعية; common list/form behavior lives in focused components. */
public class MaritalStatusPage extends MasterPage {
  public MaritalStatusPage(WebDriver driver, Settings settings) {
    super(driver, settings, "marital-status");
  }
}
