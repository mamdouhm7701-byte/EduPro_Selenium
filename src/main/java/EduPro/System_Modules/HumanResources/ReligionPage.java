package EduPro.System_Modules.HumanResources;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for الديانة; common list/form behavior lives in focused components. */
public class ReligionPage extends MasterPage {
  public ReligionPage(WebDriver driver, Settings settings) {
    super(driver, settings, "religion");
  }
}
