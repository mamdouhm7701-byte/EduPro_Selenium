package EduPro.Tests.HumanResources;

import EduPro.System_Modules.HumanResources.DepartmentPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الإدارة")
public class DepartmentTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "الإدارة — إضافة سجل مستقل والتحقق من حفظه")
  public void addDepartment() {
    addAndVerify(new DepartmentPage(driver, settings), "Department", "Departments");
  }

  @Test(groups = "ui", description = "الإدارة — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editDepartment() {
    editAndVerify(new DepartmentPage(driver, settings), "Department", "Departments");
  }

  @Test(groups = "ui", description = "الإدارة — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteDepartment() {
    deleteAndVerify(new DepartmentPage(driver, settings), "Department", "Departments");
  }
}
