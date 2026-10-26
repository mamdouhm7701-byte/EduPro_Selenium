package EduPro.Tests.Purchases;

import EduPro.System_Modules.Purchases.WarehousePage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("قائمة المخازن")
public class WarehouseTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "قائمة المخازن — إضافة سجل مستقل والتحقق من حفظه")
  public void addWarehouse() {
    addAndVerify(new WarehousePage(driver, settings), "Warehouse", "Stores");
  }

  @Test(
      groups = "ui",
      description = "قائمة المخازن — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editWarehouse() {
    editAndVerify(new WarehousePage(driver, settings), "Warehouse", "Stores");
  }

  @Test(groups = "ui", description = "قائمة المخازن — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteWarehouse() {
    deleteAndVerify(new WarehousePage(driver, settings), "Warehouse", "Stores");
  }
}
