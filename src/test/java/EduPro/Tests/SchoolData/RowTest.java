package EduPro.Tests.SchoolData;

import EduPro.System_Modules.SchoolData.RowPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الصفوف")
public class RowTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "الصفوف — إضافة سجل مستقل والتحقق من حفظه")
  public void addRow() {
    addAndVerify(new RowPage(driver, settings), "Row", "Rows");
  }

  @Test(groups = "ui", description = "الصفوف — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editRow() {
    editAndVerify(new RowPage(driver, settings), "Row", "Rows");
  }

  @Test(groups = "ui", description = "الصفوف — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteRow() {
    deleteAndVerify(new RowPage(driver, settings), "Row", "Rows");
  }
}
