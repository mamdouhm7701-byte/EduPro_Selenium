package EduPro.Tests.GeneralCodes;

import EduPro.System_Modules.GeneralCodes.BusPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الباصات")
public class BusTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "الباصات — إضافة سجل مستقل والتحقق من حفظه")
  public void addBus() {
    addAndVerify(new BusPage(driver, settings), "Bus", "Buses");
  }

  @Test(groups = "ui", description = "الباصات — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editBus() {
    editAndVerify(new BusPage(driver, settings), "Bus", "Buses");
  }

  @Test(groups = "ui", description = "الباصات — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteBus() {
    deleteAndVerify(new BusPage(driver, settings), "Bus", "Buses");
  }

  @Test(
      groups = {"ui", "sheet-expansion", "GC10-005"},
      description = "GC10-005 — إلغاء إدخال الباصات قبل الحفظ")
  public void cancelAddBus() {
    cancelAddAndVerify(new BusPage(driver, settings), "Bus", "Buses");
  }

  @Test(
      groups = {"ui", "sheet-expansion", "GC10-015"},
      description = "GC10-015 — حفظ الاسم العربي والإنجليزي بشكل مستقل")
  public void preserveBilingualBus() {
    preserveBilingualAndVerify(new BusPage(driver, settings), "Bus", "Buses");
  }
}
