package EduPro.System_Modules.EmployeeMovements;

import EduPro.System_Modules.DocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class BenefitDeductionPage extends DocumentPage {
  public BenefitDeductionPage(WebDriver driver, Settings settings) {
    super(
        driver,
        settings,
        "benefitsAndDeductions/",
        "benefitsAndDeductions/new",
        "benefitsAndDeductions/edit/{id}");
  }
}
