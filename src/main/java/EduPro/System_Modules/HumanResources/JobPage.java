package EduPro.System_Modules.HumanResources;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for المسمى الوظيفي; common list/form behavior lives in focused components. */
public class JobPage extends MasterPage {
  public JobPage(WebDriver driver, Settings settings) {
    super(driver, settings, "jop-title");
  }
}
