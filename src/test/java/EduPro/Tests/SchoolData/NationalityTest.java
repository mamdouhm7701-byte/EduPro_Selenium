package EduPro.Tests.SchoolData;

import EduPro.System_Modules.SchoolData.NationalityPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الجنسيات")
public class NationalityTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "الجنسيات — إضافة سجل مستقل والتحقق من حفظه")
  public void addNationality() {
    addAndVerify(new NationalityPage(driver, settings), "Nationality", "Nationalities");
  }

  @Test(groups = "ui", description = "الجنسيات — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editNationality() {
    editAndVerify(new NationalityPage(driver, settings), "Nationality", "Nationalities");
  }

  @Test(groups = "ui", description = "الجنسيات — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteNationality() {
    deleteAndVerify(new NationalityPage(driver, settings), "Nationality", "Nationalities");
  }
}
