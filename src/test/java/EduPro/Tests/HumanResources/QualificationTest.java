package EduPro.Tests.HumanResources;

import EduPro.System_Modules.HumanResources.QualificationPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("المؤهل")
public class QualificationTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "المؤهل — إضافة سجل مستقل والتحقق من حفظه")
  public void addQualification() {
    addAndVerify(new QualificationPage(driver, settings), "Qualification", "Qualifications");
  }

  @Test(groups = "ui", description = "المؤهل — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editQualification() {
    editAndVerify(new QualificationPage(driver, settings), "Qualification", "Qualifications");
  }

  @Test(groups = "ui", description = "المؤهل — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteQualification() {
    deleteAndVerify(new QualificationPage(driver, settings), "Qualification", "Qualifications");
  }
}
