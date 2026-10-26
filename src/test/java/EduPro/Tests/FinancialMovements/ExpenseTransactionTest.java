package EduPro.Tests.FinancialMovements;

import EduPro.System_Modules.FinancialMovements.ExpenseTransactionPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("حركة المصروفات")
public class ExpenseTransactionTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "حركة المصروفات — إضافة مستند مستقل من الواجهة")
  public void addExpenseTransaction() {
    addAndVerify(
        new ExpenseTransactionPage(driver, settings), "ExpenseTransaction", "ExpensesTransactions");
  }

  @Test(
      groups = "ui",
      description = "حركة المصروفات — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editExpenseTransaction() {
    editAndVerify(
        new ExpenseTransactionPage(driver, settings), "ExpenseTransaction", "ExpensesTransactions");
  }

  @Test(groups = "ui", description = "حركة المصروفات — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteExpenseTransaction() {
    deleteAndVerify(
        new ExpenseTransactionPage(driver, settings), "ExpenseTransaction", "ExpensesTransactions");
  }
}
