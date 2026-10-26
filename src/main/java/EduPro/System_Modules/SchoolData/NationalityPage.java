package EduPro.System_Modules.SchoolData;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for الجنسيات; common list/form behavior lives in focused components. */
public class NationalityPage extends MasterPage {
  public NationalityPage(WebDriver driver, Settings settings) {
    super(driver, settings, "nationalties");
  }
}
