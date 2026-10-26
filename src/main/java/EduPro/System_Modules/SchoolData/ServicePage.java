package EduPro.System_Modules.SchoolData;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for الخدمات; common list/form behavior lives in focused components. */
public class ServicePage extends MasterPage {
  public ServicePage(WebDriver driver, Settings settings) {
    super(driver, settings, "services");
  }
}
