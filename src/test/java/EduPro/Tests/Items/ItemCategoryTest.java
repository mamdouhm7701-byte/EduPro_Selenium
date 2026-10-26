package EduPro.Tests.Items;

import EduPro.System_Modules.Items.ItemCategoryPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("فئات الأصناف")
public class ItemCategoryTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "فئات الأصناف — إضافة سجل مستقل والتحقق من حفظه")
  public void addItemCategory() {
    addAndVerify(new ItemCategoryPage(driver, settings), "ItemCategory", "ItemCategories");
  }

  @Test(groups = "ui", description = "فئات الأصناف — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editItemCategory() {
    editAndVerify(new ItemCategoryPage(driver, settings), "ItemCategory", "ItemCategories");
  }

  @Test(groups = "ui", description = "فئات الأصناف — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteItemCategory() {
    deleteAndVerify(new ItemCategoryPage(driver, settings), "ItemCategory", "ItemCategories");
  }
}
