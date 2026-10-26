package EduPro.System_Modules.SchoolData;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for الصفوف; common list/form behavior lives in focused components. */
public class RowPage extends MasterPage {
  public RowPage(WebDriver driver, Settings settings) {
    super(driver, settings, "rows");
  }
}
