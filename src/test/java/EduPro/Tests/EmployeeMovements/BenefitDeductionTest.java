package EduPro.Tests.EmployeeMovements;

import EduPro.System_Modules.EmployeeMovements.BenefitDeductionPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("استحقاقات واستقطاعات")
public class BenefitDeductionTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "استحقاقات واستقطاعات — إضافة مستند مستقل من الواجهة")
  public void addBenefitDeduction() {
    addAndVerify(
        new BenefitDeductionPage(driver, settings),
        "BenefitDeduction",
        "EmployeeBenefitsDeductions");
  }

  @Test(
      groups = "ui",
      description = "استحقاقات واستقطاعات — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editBenefitDeduction() {
    editAndVerify(
        new BenefitDeductionPage(driver, settings),
        "BenefitDeduction",
        "EmployeeBenefitsDeductions");
  }

  @Test(
      groups = "ui",
      description = "استحقاقات واستقطاعات — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteBenefitDeduction() {
    deleteAndVerify(
        new BenefitDeductionPage(driver, settings),
        "BenefitDeduction",
        "EmployeeBenefitsDeductions");
  }
}
