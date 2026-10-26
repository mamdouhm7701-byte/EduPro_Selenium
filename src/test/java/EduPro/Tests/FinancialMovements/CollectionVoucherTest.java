package EduPro.Tests.FinancialMovements;

import EduPro.System_Modules.FinancialMovements.CollectionVoucherPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("سند قبض")
public class CollectionVoucherTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "سند قبض — إضافة مستند مستقل من الواجهة")
  public void addCollectionVoucher() {
    addAndVerify(
        new CollectionVoucherPage(driver, settings), "CollectionVoucher", "CollectionVouchers");
  }

  @Test(groups = "ui", description = "سند قبض — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editCollectionVoucher() {
    editAndVerify(
        new CollectionVoucherPage(driver, settings), "CollectionVoucher", "CollectionVouchers");
  }

  @Test(groups = "ui", description = "سند قبض — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteCollectionVoucher() {
    deleteAndVerify(
        new CollectionVoucherPage(driver, settings), "CollectionVoucher", "CollectionVouchers");
  }
}
