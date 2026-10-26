package EduPro.Tests.SchoolData;

import EduPro.System_Modules.SchoolData.StudentPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الطلاب")
public class StudentTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "الطلاب — إضافة سجل مستقل والتحقق من حفظه")
  public void addStudent() {
    addAndVerify(new StudentPage(driver, settings), "Student", "Students");
  }

  @Test(groups = "ui", description = "الطلاب — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editStudent() {
    editAndVerify(new StudentPage(driver, settings), "Student", "Students");
  }

  @Test(groups = "ui", description = "الطلاب — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteStudent() {
    deleteAndVerify(new StudentPage(driver, settings), "Student", "Students");
  }
}
