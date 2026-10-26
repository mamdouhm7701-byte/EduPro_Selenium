package EduPro.Tests.GeneralCodes;

import EduPro.System_Modules.GeneralCodes.AreaPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("المناطق")
public class AreaTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "المناطق — إضافة سجل مستقل والتحقق من حفظه")
  public void addArea() {
    addAndVerify(new AreaPage(driver, settings), "Area", "Areas");
  }

  @Test(groups = "ui", description = "المناطق — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editArea() {
    editAndVerify(new AreaPage(driver, settings), "Area", "Areas");
  }

  @Test(groups = "ui", description = "المناطق — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteArea() {
    deleteAndVerify(new AreaPage(driver, settings), "Area", "Areas");
  }

  @Test(
      groups = {"ui", "sheet-expansion", "GC08-005"},
      description = "GC08-005 — إلغاء إدخال المناطق قبل الحفظ")
  public void cancelAddArea() {
    cancelAddAndVerify(new AreaPage(driver, settings), "Area", "Areas");
  }

  @Test(
      groups = {"ui", "sheet-expansion", "GC08-015"},
      description = "GC08-015 — حفظ الاسم العربي والإنجليزي بشكل مستقل")
  public void preserveBilingualArea() {
    preserveBilingualAndVerify(new AreaPage(driver, settings), "Area", "Areas");
  }
}
