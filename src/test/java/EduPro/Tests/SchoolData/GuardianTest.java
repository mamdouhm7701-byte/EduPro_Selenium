package EduPro.Tests.SchoolData;

import EduPro.System_Modules.SchoolData.GuardianPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("ولي الأمر")
public class GuardianTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "ولي الأمر — إضافة سجل مستقل والتحقق من حفظه")
  public void addGuardian() {
    addAndVerify(new GuardianPage(driver, settings), "Guardian", "Guardians");
  }

  @Test(groups = "ui", description = "ولي الأمر — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editGuardian() {
    editAndVerify(new GuardianPage(driver, settings), "Guardian", "Guardians");
  }

  @Test(groups = "ui", description = "ولي الأمر — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteGuardian() {
    deleteAndVerify(new GuardianPage(driver, settings), "Guardian", "Guardians");
  }
}
