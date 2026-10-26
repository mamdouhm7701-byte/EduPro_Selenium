package EduPro.Tests.Inventory;

import EduPro.System_Modules.Inventory.OverflowAdjustmentPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("تسوية الفائض")
public class OverflowAdjustmentTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "تسوية الفائض — إضافة مستند مستقل من الواجهة")
  public void addOverflowAdjustment() {
    addAndVerify(
        new OverflowAdjustmentPage(driver, settings),
        "OverflowAdjustment",
        "ItemTransactions/OverflowAdjustment");
  }

  @Test(
      groups = "ui",
      description = "تسوية الفائض — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editOverflowAdjustment() {
    editAndVerify(
        new OverflowAdjustmentPage(driver, settings),
        "OverflowAdjustment",
        "ItemTransactions/OverflowAdjustment");
  }

  @Test(groups = "ui", description = "تسوية الفائض — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteOverflowAdjustment() {
    deleteAndVerify(
        new OverflowAdjustmentPage(driver, settings),
        "OverflowAdjustment",
        "ItemTransactions/OverflowAdjustment");
  }
}
