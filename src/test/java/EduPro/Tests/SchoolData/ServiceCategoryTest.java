package EduPro.Tests.SchoolData;

import EduPro.System_Modules.SchoolData.ServiceCategoryPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("تصنيف الخدمات")
public class ServiceCategoryTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "تصنيف الخدمات — إضافة سجل مستقل والتحقق من حفظه")
  public void addServiceCategory() {
    addAndVerify(
        new ServiceCategoryPage(driver, settings), "ServiceCategory", "ServicesCategories");
  }

  @Test(
      groups = "ui",
      description = "تصنيف الخدمات — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editServiceCategory() {
    editAndVerify(
        new ServiceCategoryPage(driver, settings), "ServiceCategory", "ServicesCategories");
  }

  @Test(groups = "ui", description = "تصنيف الخدمات — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteServiceCategory() {
    deleteAndVerify(
        new ServiceCategoryPage(driver, settings), "ServiceCategory", "ServicesCategories");
  }
}
