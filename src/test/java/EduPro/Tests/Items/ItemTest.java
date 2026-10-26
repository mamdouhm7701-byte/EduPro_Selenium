package EduPro.Tests.Items;

import EduPro.System_Modules.Items.ItemPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("قائمة الأصناف")
public class ItemTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "قائمة الأصناف — إضافة سجل مستقل والتحقق من حفظه")
  public void addItem() {
    addAndVerify(new ItemPage(driver, settings), "Item", "Items");
  }

  @Test(
      groups = "ui",
      description = "قائمة الأصناف — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editItem() {
    editAndVerify(new ItemPage(driver, settings), "Item", "Items");
  }

  @Test(groups = "ui", description = "قائمة الأصناف — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteItem() {
    deleteAndVerify(new ItemPage(driver, settings), "Item", "Items");
  }
}
