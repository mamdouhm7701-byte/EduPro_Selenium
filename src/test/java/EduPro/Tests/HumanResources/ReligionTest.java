package EduPro.Tests.HumanResources;

import EduPro.System_Modules.HumanResources.ReligionPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الديانة")
public class ReligionTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "الديانة — إضافة سجل مستقل والتحقق من حفظه")
  public void addReligion() {
    addAndVerify(new ReligionPage(driver, settings), "Religion", "Religions");
  }

  @Test(groups = "ui", description = "الديانة — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editReligion() {
    editAndVerify(new ReligionPage(driver, settings), "Religion", "Religions");
  }

  @Test(groups = "ui", description = "الديانة — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteReligion() {
    deleteAndVerify(new ReligionPage(driver, settings), "Religion", "Religions");
  }
}
