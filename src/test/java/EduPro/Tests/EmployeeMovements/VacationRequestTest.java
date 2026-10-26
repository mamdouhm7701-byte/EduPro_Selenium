package EduPro.Tests.EmployeeMovements;

import EduPro.System_Modules.EmployeeMovements.VacationRequestPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("طلب إجازة")
public class VacationRequestTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "طلب إجازة — إضافة مستند مستقل من الواجهة")
  public void addVacationRequest() {
    addAndVerify(new VacationRequestPage(driver, settings), "VacationRequest", "RequestVacation");
  }

  @Test(groups = "ui", description = "طلب إجازة — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editVacationRequest() {
    editAndVerify(new VacationRequestPage(driver, settings), "VacationRequest", "RequestVacation");
  }

  @Test(groups = "ui", description = "طلب إجازة — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteVacationRequest() {
    deleteAndVerify(
        new VacationRequestPage(driver, settings), "VacationRequest", "RequestVacation");
  }
}
