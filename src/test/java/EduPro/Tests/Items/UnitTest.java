package EduPro.Tests.Items;

import EduPro.System_Modules.Items.UnitPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الوحدات")
public class UnitTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "الوحدات — إضافة سجل مستقل والتحقق من حفظه")
  public void addUnit() {
    addAndVerify(new UnitPage(driver, settings), "Unit", "Units");
  }

  @Test(groups = "ui", description = "الوحدات — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editUnit() {
    editAndVerify(new UnitPage(driver, settings), "Unit", "Units");
  }

  @Test(groups = "ui", description = "الوحدات — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteUnit() {
    deleteAndVerify(new UnitPage(driver, settings), "Unit", "Units");
  }
}
