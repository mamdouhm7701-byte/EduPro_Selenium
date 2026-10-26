package EduPro.System_Modules.HumanResources;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for الإدارة; common list/form behavior lives in focused components. */
public class DepartmentPage extends MasterPage {
  public DepartmentPage(WebDriver driver, Settings settings) {
    super(driver, settings, "mangement");
  }
}
