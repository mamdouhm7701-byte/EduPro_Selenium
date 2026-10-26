package EduPro.Tests.Invoices;

import EduPro.System_Modules.Invoices.ReturnInvoicePage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("مرتجع مبيعات")
public class ReturnInvoiceTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "مرتجع مبيعات — إضافة مستند مستقل من الواجهة")
  public void addReturnInvoice() {
    addAndVerify(new ReturnInvoicePage(driver, settings), "ReturnInvoice", "Invoices");
  }

  @Test(
      groups = "ui",
      description = "مرتجع مبيعات — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editReturnInvoice() {
    editAndVerify(new ReturnInvoicePage(driver, settings), "ReturnInvoice", "Invoices");
  }

  @Test(groups = "ui", description = "مرتجع مبيعات — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteReturnInvoice() {
    deleteAndVerify(new ReturnInvoicePage(driver, settings), "ReturnInvoice", "Invoices");
  }
}
