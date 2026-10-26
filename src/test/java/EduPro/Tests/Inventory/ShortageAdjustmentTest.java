package EduPro.Tests.Inventory;

import EduPro.System_Modules.Inventory.ShortageAdjustmentPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("تسوية العجز")
public class ShortageAdjustmentTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "تسوية العجز — إضافة مستند مستقل من الواجهة")
  public void addShortageAdjustment() {
    addAndVerify(
        new ShortageAdjustmentPage(driver, settings),
        "ShortageAdjustment",
        "ItemTransactions/ShortageAdjustment");
  }

  @Test(groups = "ui", description = "تسوية العجز — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editShortageAdjustment() {
    editAndVerify(
        new ShortageAdjustmentPage(driver, settings),
        "ShortageAdjustment",
        "ItemTransactions/ShortageAdjustment");
  }

  @Test(groups = "ui", description = "تسوية العجز — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteShortageAdjustment() {
    deleteAndVerify(
        new ShortageAdjustmentPage(driver, settings),
        "ShortageAdjustment",
        "ItemTransactions/ShortageAdjustment");
  }
}
