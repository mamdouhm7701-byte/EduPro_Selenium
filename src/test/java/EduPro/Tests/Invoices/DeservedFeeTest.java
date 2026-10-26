package EduPro.Tests.Invoices;

import EduPro.System_Modules.Invoices.DeservedFeePage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("رسوم مستحقة")
public class DeservedFeeTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "رسوم مستحقة — إضافة مستند مستقل من الواجهة")
  public void addDeservedFee() {
    addAndVerify(new DeservedFeePage(driver, settings), "DeservedFee", "DeservedFees");
  }

  @Test(groups = "ui", description = "رسوم مستحقة — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editDeservedFee() {
    editAndVerify(new DeservedFeePage(driver, settings), "DeservedFee", "DeservedFees");
  }

  @Test(groups = "ui", description = "رسوم مستحقة — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteDeservedFee() {
    deleteAndVerify(new DeservedFeePage(driver, settings), "DeservedFee", "DeservedFees");
  }
}
