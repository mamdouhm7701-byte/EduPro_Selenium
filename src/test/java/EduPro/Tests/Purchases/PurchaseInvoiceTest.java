package EduPro.Tests.Purchases;

import EduPro.System_Modules.Purchases.PurchaseInvoicePage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("فاتورة مشتريات")
public class PurchaseInvoiceTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "فاتورة مشتريات — إضافة مستند مستقل من الواجهة")
  public void addPurchaseInvoice() {
    addAndVerify(
        new PurchaseInvoicePage(driver, settings), "PurchaseInvoice", "ItemTransactions/purch");
  }

  @Test(
      groups = "ui",
      description = "فاتورة مشتريات — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editPurchaseInvoice() {
    editAndVerify(
        new PurchaseInvoicePage(driver, settings), "PurchaseInvoice", "ItemTransactions/purch");
  }

  @Test(groups = "ui", description = "فاتورة مشتريات — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deletePurchaseInvoice() {
    deleteAndVerify(
        new PurchaseInvoicePage(driver, settings), "PurchaseInvoice", "ItemTransactions/purch");
  }
}
