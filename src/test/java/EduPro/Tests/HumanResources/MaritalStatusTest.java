package EduPro.Tests.HumanResources;

import EduPro.System_Modules.HumanResources.MaritalStatusPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الحالة الاجتماعية")
public class MaritalStatusTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "الحالة الاجتماعية — إضافة سجل مستقل والتحقق من حفظه")
  public void addMaritalStatus() {
    addAndVerify(new MaritalStatusPage(driver, settings), "MaritalStatus", "MaritalStatuses");
  }

  @Test(
      groups = "ui",
      description = "الحالة الاجتماعية — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editMaritalStatus() {
    editAndVerify(new MaritalStatusPage(driver, settings), "MaritalStatus", "MaritalStatuses");
  }

  @Test(groups = "ui", description = "الحالة الاجتماعية — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteMaritalStatus() {
    deleteAndVerify(new MaritalStatusPage(driver, settings), "MaritalStatus", "MaritalStatuses");
  }
}
