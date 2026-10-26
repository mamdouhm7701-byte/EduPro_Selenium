package EduPro.Tests.SchoolData;

import EduPro.System_Modules.SchoolData.StagePage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("المراحل")
public class StageTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "المراحل — إضافة سجل مستقل والتحقق من حفظه")
  public void addStage() {
    addAndVerify(new StagePage(driver, settings), "Stage", "Stages");
  }

  @Test(groups = "ui", description = "المراحل — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editStage() {
    editAndVerify(new StagePage(driver, settings), "Stage", "Stages");
  }

  @Test(groups = "ui", description = "المراحل — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteStage() {
    deleteAndVerify(new StagePage(driver, settings), "Stage", "Stages");
  }
}
