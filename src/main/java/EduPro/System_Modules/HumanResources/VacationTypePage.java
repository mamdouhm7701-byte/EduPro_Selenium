package EduPro.System_Modules.HumanResources;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for أنواع الإجازات; common list/form behavior lives in focused components. */
public class VacationTypePage extends MasterPage {
  public VacationTypePage(WebDriver driver, Settings settings) {
    super(driver, settings, "typeVacations");
  }
}
