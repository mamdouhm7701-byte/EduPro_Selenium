package EduPro.Tests.Stores;

import EduPro.System_Modules.Stores.AdditionOrderPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("إذن استلام")
public class AdditionOrderTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "إذن استلام — إضافة مستند مستقل من الواجهة")
  public void addAdditionOrder() {
    addAndVerify(
        new AdditionOrderPage(driver, settings), "AdditionOrder", "ItemTransactions/additionOrder");
  }

  @Test(groups = "ui", description = "إذن استلام — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editAdditionOrder() {
    editAndVerify(
        new AdditionOrderPage(driver, settings), "AdditionOrder", "ItemTransactions/additionOrder");
  }

  @Test(groups = "ui", description = "إذن استلام — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteAdditionOrder() {
    deleteAndVerify(
        new AdditionOrderPage(driver, settings), "AdditionOrder", "ItemTransactions/additionOrder");
  }
}
