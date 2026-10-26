package EduPro.System_Modules.SchoolData;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for تصنيف الخدمات; common list/form behavior lives in focused components. */
public class ServiceCategoryPage extends MasterPage {
  public ServiceCategoryPage(WebDriver driver, Settings settings) {
    super(driver, settings, "serviceCategories");
  }
}
