package EduPro.System_Modules.HumanResources;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for الاستحقاق والاستقطاع; common list/form behavior lives in focused components. */
public class SalaryItemPage extends MasterPage {
  public SalaryItemPage(WebDriver driver, Settings settings) {
    super(driver, settings, "salary-items");
  }
}
