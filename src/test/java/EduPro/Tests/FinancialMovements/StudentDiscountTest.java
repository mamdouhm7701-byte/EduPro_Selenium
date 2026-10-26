package EduPro.Tests.FinancialMovements;

import EduPro.System_Modules.FinancialMovements.StudentDiscountPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("خصومات الطلاب")
public class StudentDiscountTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "خصومات الطلاب — إضافة مستند مستقل من الواجهة")
  public void addStudentDiscount() {
    addAndVerify(new StudentDiscountPage(driver, settings), "StudentDiscount", "StudentDiscounts");
  }

  @Test(
      groups = "ui",
      description = "خصومات الطلاب — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editStudentDiscount() {
    editAndVerify(new StudentDiscountPage(driver, settings), "StudentDiscount", "StudentDiscounts");
  }

  @Test(groups = "ui", description = "خصومات الطلاب — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteStudentDiscount() {
    deleteAndVerify(
        new StudentDiscountPage(driver, settings), "StudentDiscount", "StudentDiscounts");
  }
}
