package EduPro.Tests.SchoolData;

import EduPro.System_Modules.SchoolData.StudentStatusPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("حالات الطلاب")
public class StudentStatusTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "حالات الطلاب — إضافة سجل مستقل والتحقق من حفظه")
  public void addStudentStatus() {
    addAndVerify(new StudentStatusPage(driver, settings), "StudentStatus", "StudentStatuses");
  }

  @Test(groups = "ui", description = "حالات الطلاب — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editStudentStatus() {
    editAndVerify(new StudentStatusPage(driver, settings), "StudentStatus", "StudentStatuses");
  }

  @Test(groups = "ui", description = "حالات الطلاب — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteStudentStatus() {
    deleteAndVerify(new StudentStatusPage(driver, settings), "StudentStatus", "StudentStatuses");
  }
}
