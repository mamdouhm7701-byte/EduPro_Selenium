package EduPro.System_Modules.EmployeeMovements;

import EduPro.System_Modules.DocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class AdvancePaymentPage extends DocumentPage {
  public AdvancePaymentPage(WebDriver driver, Settings settings) {
    super(
        driver,
        settings,
        "employeeAdvancePayment/",
        "employeeAdvancePayment/new",
        "employeeAdvancePayment/edit/{id}");
  }
}
