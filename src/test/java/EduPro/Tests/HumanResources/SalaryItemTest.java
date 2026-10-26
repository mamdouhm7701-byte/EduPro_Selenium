package EduPro.Tests.HumanResources;

import EduPro.System_Modules.HumanResources.SalaryItemPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الاستحقاق والاستقطاع")
public class SalaryItemTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "الاستحقاق والاستقطاع — إضافة سجل مستقل والتحقق من حفظه")
  public void addSalaryItem() {
    addAndVerify(new SalaryItemPage(driver, settings), "SalaryItem", "SalaryItems");
  }

  @Test(
      groups = "ui",
      description = "الاستحقاق والاستقطاع — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editSalaryItem() {
    editAndVerify(new SalaryItemPage(driver, settings), "SalaryItem", "SalaryItems");
  }

  @Test(groups = "ui", description = "الاستحقاق والاستقطاع — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteSalaryItem() {
    deleteAndVerify(new SalaryItemPage(driver, settings), "SalaryItem", "SalaryItems");
  }
}
