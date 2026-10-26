package EduPro.System_Modules.SchoolData;

import EduPro.System_Modules.EntityPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class GuardianPage extends EntityPage {
  public GuardianPage(WebDriver driver, Settings settings) {
    super(driver, settings, "guardians/");
  }
}
