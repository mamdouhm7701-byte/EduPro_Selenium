package EduPro.System_Modules.EmployeeMovements;

import EduPro.System_Modules.DocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class VacationRequestPage extends DocumentPage {
  public VacationRequestPage(WebDriver driver, Settings settings) {
    super(driver, settings, "vacationRequest/", "vacationRequest/new", "vacationRequest/edit/{id}");
  }
}
