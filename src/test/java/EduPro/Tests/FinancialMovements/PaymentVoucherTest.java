package EduPro.Tests.FinancialMovements;

import EduPro.System_Modules.FinancialMovements.PaymentVoucherPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("سند دفع")
public class PaymentVoucherTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "سند دفع — إضافة مستند مستقل من الواجهة")
  public void addPaymentVoucher() {
    addAndVerify(new PaymentVoucherPage(driver, settings), "PaymentVoucher", "PaymentVouchers");
  }

  @Test(groups = "ui", description = "سند دفع — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editPaymentVoucher() {
    editAndVerify(new PaymentVoucherPage(driver, settings), "PaymentVoucher", "PaymentVouchers");
  }

  @Test(groups = "ui", description = "سند دفع — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deletePaymentVoucher() {
    deleteAndVerify(new PaymentVoucherPage(driver, settings), "PaymentVoucher", "PaymentVouchers");
  }
}
