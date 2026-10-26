package EduPro.Tests.HumanResources;

import EduPro.System_Modules.HumanResources.VacationTypePage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("أنواع الإجازات")
public class VacationTypeTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "أنواع الإجازات — إضافة سجل مستقل والتحقق من حفظه")
  public void addVacationType() {
    addAndVerify(new VacationTypePage(driver, settings), "VacationType", "TypesVacations");
  }

  @Test(
      groups = "ui",
      description = "أنواع الإجازات — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editVacationType() {
    editAndVerify(new VacationTypePage(driver, settings), "VacationType", "TypesVacations");
  }

  @Test(groups = "ui", description = "أنواع الإجازات — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteVacationType() {
    deleteAndVerify(new VacationTypePage(driver, settings), "VacationType", "TypesVacations");
  }
}
