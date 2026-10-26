package EduPro.Tests.HumanResources;

import EduPro.System_Modules.HumanResources.SectionPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الأقسام")
public class SectionTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "الأقسام — إضافة سجل مستقل والتحقق من حفظه")
  public void addSection() {
    addAndVerify(new SectionPage(driver, settings), "Section", "Divisions");
  }

  @Test(groups = "ui", description = "الأقسام — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editSection() {
    editAndVerify(new SectionPage(driver, settings), "Section", "Divisions");
  }

  @Test(groups = "ui", description = "الأقسام — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteSection() {
    deleteAndVerify(new SectionPage(driver, settings), "Section", "Divisions");
  }
}
