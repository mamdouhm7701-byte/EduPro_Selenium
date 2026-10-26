package EduPro.Tests.SchoolData;

import EduPro.System_Modules.SchoolData.ClassroomPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الفصول")
public class ClassroomTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "الفصول — إضافة سجل مستقل والتحقق من حفظه")
  public void addClassroom() {
    addAndVerify(new ClassroomPage(driver, settings), "Classroom", "Classrooms");
  }

  @Test(groups = "ui", description = "الفصول — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editClassroom() {
    editAndVerify(new ClassroomPage(driver, settings), "Classroom", "Classrooms");
  }

  @Test(groups = "ui", description = "الفصول — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteClassroom() {
    deleteAndVerify(new ClassroomPage(driver, settings), "Classroom", "Classrooms");
  }
}
