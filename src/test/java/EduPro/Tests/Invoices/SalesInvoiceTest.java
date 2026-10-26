package EduPro.Tests.Invoices;

import EduPro.System_Modules.Invoices.SalesInvoicePage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("فاتورة مبيعات")
public class SalesInvoiceTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "فاتورة مبيعات — إضافة مستند مستقل من الواجهة")
  public void addSalesInvoice() {
    addAndVerify(new SalesInvoicePage(driver, settings), "SalesInvoice", "Invoices");
  }

  @Test(
      groups = "ui",
      description = "فاتورة مبيعات — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editSalesInvoice() {
    editAndVerify(new SalesInvoicePage(driver, settings), "SalesInvoice", "Invoices");
  }

  @Test(groups = "ui", description = "فاتورة مبيعات — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteSalesInvoice() {
    deleteAndVerify(new SalesInvoicePage(driver, settings), "SalesInvoice", "Invoices");
  }
}
