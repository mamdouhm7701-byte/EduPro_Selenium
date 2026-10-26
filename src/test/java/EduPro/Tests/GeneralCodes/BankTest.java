package EduPro.Tests.GeneralCodes;

import EduPro.System_Modules.GeneralCodes.BankPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("البنوك")
public class BankTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "البنوك — إضافة سجل مستقل والتحقق من حفظه")
  public void addBank() {
    addAndVerify(new BankPage(driver, settings), "Bank", "Banks");
  }

  @Test(groups = "ui", description = "البنوك — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editBank() {
    editAndVerify(new BankPage(driver, settings), "Bank", "Banks");
  }

  @Test(groups = "ui", description = "البنوك — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteBank() {
    deleteAndVerify(new BankPage(driver, settings), "Bank", "Banks");
  }

  @Test(
      groups = {"ui", "sheet-expansion", "GC04-005"},
      description = "GC04-005 — إلغاء إدخال البنوك قبل الحفظ")
  public void cancelAddBank() {
    cancelAddAndVerify(new BankPage(driver, settings), "Bank", "Banks");
  }

  @Test(
      groups = {"ui", "sheet-expansion", "GC04-015"},
      description = "GC04-015 — حفظ الاسم العربي والإنجليزي بشكل مستقل")
  public void preserveBilingualBank() {
    preserveBilingualAndVerify(new BankPage(driver, settings), "Bank", "Banks");
  }
}
