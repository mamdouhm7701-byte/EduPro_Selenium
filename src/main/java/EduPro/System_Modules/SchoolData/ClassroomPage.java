package EduPro.System_Modules.SchoolData;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for الفصول; common list/form behavior lives in focused components. */
public class ClassroomPage extends MasterPage {
  public ClassroomPage(WebDriver driver, Settings settings) {
    super(driver, settings, "classRooms");
  }
}
