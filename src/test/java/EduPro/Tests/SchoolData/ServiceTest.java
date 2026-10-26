package EduPro.Tests.SchoolData;

import EduPro.System_Modules.SchoolData.ServicePage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الخدمات")
public class ServiceTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "الخدمات — إضافة سجل مستقل والتحقق من حفظه")
  public void addService() {
    addAndVerify(new ServicePage(driver, settings), "Service", "Services");
  }

  @Test(groups = "ui", description = "الخدمات — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editService() {
    editAndVerify(new ServicePage(driver, settings), "Service", "Services");
  }

  @Test(groups = "ui", description = "الخدمات — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteService() {
    deleteAndVerify(new ServicePage(driver, settings), "Service", "Services");
  }
}
