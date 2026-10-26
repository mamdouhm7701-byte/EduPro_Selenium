package EduPro.Tests.EmployeeMovements;

import EduPro.System_Modules.EmployeeMovements.AdvancePaymentPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("السلف")
public class AdvancePaymentTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "السلف — إضافة مستند مستقل من الواجهة")
  public void addAdvancePayment() {
    addAndVerify(
        new AdvancePaymentPage(driver, settings), "AdvancePayment", "EmployeeBenefitsDeductions");
  }

  @Test(groups = "ui", description = "السلف — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editAdvancePayment() {
    editAndVerify(
        new AdvancePaymentPage(driver, settings), "AdvancePayment", "EmployeeBenefitsDeductions");
  }

  @Test(groups = "ui", description = "السلف — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteAdvancePayment() {
    deleteAndVerify(
        new AdvancePaymentPage(driver, settings), "AdvancePayment", "EmployeeBenefitsDeductions");
  }
}
