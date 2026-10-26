package EduPro.System_Modules.Items;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for فئات الأصناف; common list/form behavior lives in focused components. */
public class ItemCategoryPage extends MasterPage {
  public ItemCategoryPage(WebDriver driver, Settings settings) {
    super(driver, settings, "items-category");
  }
}
