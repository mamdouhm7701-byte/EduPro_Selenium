package EduPro.Tests.GeneralCodes;

import EduPro.System_Modules.GeneralCodes.SafePage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الخزن")
public class SafeTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "الخزن — إضافة سجل مستقل والتحقق من حفظه")
  public void addSafe() {
    addAndVerify(new SafePage(driver, settings), "Safe", "Safes");
  }

  @Test(groups = "ui", description = "الخزن — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editSafe() {
    editAndVerify(new SafePage(driver, settings), "Safe", "Safes");
  }

  @Test(groups = "ui", description = "الخزن — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteSafe() {
    deleteAndVerify(new SafePage(driver, settings), "Safe", "Safes");
  }

  @Test(
      groups = {"ui", "sheet-expansion", "GC06-005"},
      description = "GC06-005 — إلغاء إدخال الخزن قبل الحفظ")
  public void cancelAddSafe() {
    cancelAddAndVerify(new SafePage(driver, settings), "Safe", "Safes");
  }

  @Test(
      groups = {"ui", "sheet-expansion", "GC06-015"},
      description = "GC06-015 — حفظ الاسم العربي والإنجليزي بشكل مستقل")
  public void preserveBilingualSafe() {
    preserveBilingualAndVerify(new SafePage(driver, settings), "Safe", "Safes");
  }
}
