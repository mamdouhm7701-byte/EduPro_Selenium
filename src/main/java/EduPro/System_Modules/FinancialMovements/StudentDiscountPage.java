package EduPro.System_Modules.FinancialMovements;

import EduPro.Components.CheckboxFields;
import EduPro.Models.DocumentData;
import EduPro.System_Modules.DocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class StudentDiscountPage extends DocumentPage {
  public StudentDiscountPage(WebDriver driver, Settings settings) {
    super(
        driver,
        settings,
        "studentDiscounts/",
        "studentDiscounts/new",
        "studentDiscounts/edit/{id}");
  }

  @Override
  public void fill(DocumentData data) {
    super.fill(data);
    new CheckboxFields(driver).selectIfPresent("خصم مبكر");
    actions.click(
        By.xpath(
            "//button[normalize-space()='إضافة'][.//*[local-name()='svg' and contains(@class,'feather-plus')]]"));
  }
}
