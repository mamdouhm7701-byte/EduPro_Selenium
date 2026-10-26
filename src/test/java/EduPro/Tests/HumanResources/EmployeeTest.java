package EduPro.Tests.HumanResources;

import EduPro.System_Modules.HumanResources.EmployeePage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الموظفون")
public class EmployeeTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "الموظفون — إضافة سجل مستقل والتحقق من حفظه")
  public void addEmployee() {
    addAndVerify(new EmployeePage(driver, settings), "Employee", "Employees");
  }

  @Test(groups = "ui", description = "الموظفون — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editEmployee() {
    editAndVerify(new EmployeePage(driver, settings), "Employee", "Employees");
  }

  @Test(groups = "ui", description = "الموظفون — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteEmployee() {
    deleteAndVerify(new EmployeePage(driver, settings), "Employee", "Employees");
  }
}
