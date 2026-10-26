package EduPro.System_Modules.HumanResources;

import EduPro.System_Modules.EntityPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class EmployeePage extends EntityPage {
  public EmployeePage(WebDriver driver, Settings settings) {
    super(driver, settings, "employees/");
  }
}
