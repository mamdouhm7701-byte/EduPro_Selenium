package EduPro.System_Modules.SchoolData;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for المراحل; common list/form behavior lives in focused components. */
public class StagePage extends MasterPage {
  public StagePage(WebDriver driver, Settings settings) {
    super(driver, settings, "stages");
  }
}
