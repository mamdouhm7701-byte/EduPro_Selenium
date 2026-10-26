package EduPro.Tests.FinancialMovements;

import EduPro.System_Modules.FinancialMovements.IncomeTransactionPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("حركة الإيرادات")
public class IncomeTransactionTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "حركة الإيرادات — إضافة مستند مستقل من الواجهة")
  public void addIncomeTransaction() {
    addAndVerify(
        new IncomeTransactionPage(driver, settings), "IncomeTransaction", "IncomeTransactions");
  }

  @Test(
      groups = "ui",
      description = "حركة الإيرادات — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editIncomeTransaction() {
    editAndVerify(
        new IncomeTransactionPage(driver, settings), "IncomeTransaction", "IncomeTransactions");
  }

  @Test(groups = "ui", description = "حركة الإيرادات — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteIncomeTransaction() {
    deleteAndVerify(
        new IncomeTransactionPage(driver, settings), "IncomeTransaction", "IncomeTransactions");
  }
}
