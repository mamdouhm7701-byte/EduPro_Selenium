package EduPro.System_Modules.SchoolData;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for حالات الطلاب; common list/form behavior lives in focused components. */
public class StudentStatusPage extends MasterPage {
  public StudentStatusPage(WebDriver driver, Settings settings) {
    super(driver, settings, "studentStatuses");
  }
}
