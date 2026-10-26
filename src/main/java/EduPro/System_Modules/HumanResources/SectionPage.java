package EduPro.System_Modules.HumanResources;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for الأقسام; common list/form behavior lives in focused components. */
public class SectionPage extends MasterPage {
  public SectionPage(WebDriver driver, Settings settings) {
    super(driver, settings, "sections");
  }
}
