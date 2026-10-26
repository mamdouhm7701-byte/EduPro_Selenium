package EduPro.Tests.Stores;

import EduPro.System_Modules.Stores.DamageAdjustmentPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("تسوية التوالف")
public class DamageAdjustmentTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "تسوية التوالف — إضافة مستند مستقل من الواجهة")
  public void addDamageAdjustment() {
    addAndVerify(
        new DamageAdjustmentPage(driver, settings),
        "DamageAdjustment",
        "ItemTransactions/DamageAdjustment");
  }

  @Test(
      groups = "ui",
      description = "تسوية التوالف — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editDamageAdjustment() {
    editAndVerify(
        new DamageAdjustmentPage(driver, settings),
        "DamageAdjustment",
        "ItemTransactions/DamageAdjustment");
  }

  @Test(groups = "ui", description = "تسوية التوالف — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteDamageAdjustment() {
    deleteAndVerify(
        new DamageAdjustmentPage(driver, settings),
        "DamageAdjustment",
        "ItemTransactions/DamageAdjustment");
  }
}
