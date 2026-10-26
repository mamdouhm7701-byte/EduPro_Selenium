package EduPro.Tests.Stores;

import EduPro.System_Modules.Stores.StorageTransferPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("تحويل بين المخازن")
public class StorageTransferTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "تحويل بين المخازن — إضافة مستند مستقل من الواجهة")
  public void addStorageTransfer() {
    addAndVerify(
        new StorageTransferPage(driver, settings),
        "StorageTransfer",
        "ItemTransactions/storageTransfer");
  }

  @Test(
      groups = "ui",
      description = "تحويل بين المخازن — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editStorageTransfer() {
    editAndVerify(
        new StorageTransferPage(driver, settings),
        "StorageTransfer",
        "ItemTransactions/storageTransfer");
  }

  @Test(groups = "ui", description = "تحويل بين المخازن — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteStorageTransfer() {
    deleteAndVerify(
        new StorageTransferPage(driver, settings),
        "StorageTransfer",
        "ItemTransactions/storageTransfer");
  }
}
