package EduPro.Tests.HumanResources;

import EduPro.System_Modules.HumanResources.JobPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("المسمى الوظيفي")
public class JobTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "المسمى الوظيفي — إضافة سجل مستقل والتحقق من حفظه")
  public void addJob() {
    addAndVerify(new JobPage(driver, settings), "Job", "Jobs");
  }

  @Test(
      groups = "ui",
      description = "المسمى الوظيفي — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editJob() {
    editAndVerify(new JobPage(driver, settings), "Job", "Jobs");
  }

  @Test(groups = "ui", description = "المسمى الوظيفي — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteJob() {
    deleteAndVerify(new JobPage(driver, settings), "Job", "Jobs");
  }
}
