package EduPro.Tests.GeneralCodes;

import EduPro.System_Modules.GeneralCodes.ExpensePage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("المصروفات")
public class ExpenseTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "المصروفات — إضافة سجل مستقل والتحقق من حفظه")
  public void addExpense() {
    addAndVerify(new ExpensePage(driver, settings), "Expense", "Expenses");
  }

  @Test(groups = "ui", description = "المصروفات — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editExpense() {
    editAndVerify(new ExpensePage(driver, settings), "Expense", "Expenses");
  }

  @Test(groups = "ui", description = "المصروفات — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteExpense() {
    deleteAndVerify(new ExpensePage(driver, settings), "Expense", "Expenses");
  }

  @Test(
      groups = {"ui", "sheet-expansion", "GC02-005"},
      description = "GC02-005 — إلغاء إدخال المصروفات قبل الحفظ")
  public void cancelAddExpense() {
    cancelAddAndVerify(new ExpensePage(driver, settings), "Expense", "Expenses");
  }

  @Test(
      groups = {"ui", "sheet-expansion", "GC02-015"},
      description = "GC02-015 — حفظ الاسم العربي والإنجليزي بشكل مستقل")
  public void preserveBilingualExpense() {
    preserveBilingualAndVerify(new ExpensePage(driver, settings), "Expense", "Expenses");
  }
}
