package EduPro.Tests.FinancialMovements;
import EduPro.System_Modules.FinancialMovements.TemporaryVoucherPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;
@Feature("سند قبض مؤقت")
public class TemporaryVoucherTest extends DocumentScenarioTest {
    @Test(groups="ui",description="سند قبض مؤقت — إضافة مستند مستقل من الواجهة")
    public void addTemporaryVoucher() {addAndVerify(new TemporaryVoucherPage(driver,settings),"TemporaryVoucher","CollectionVouchers");}
    @Test(groups="ui",description="سند قبض مؤقت — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
    public void editTemporaryVoucher() {editAndVerify(new TemporaryVoucherPage(driver,settings),"TemporaryVoucher","CollectionVouchers");}
    @Test(groups="ui",description="سند قبض مؤقت — حذف مستند مجهز للحالة والتحقق من غيابه")
    public void deleteTemporaryVoucher() {deleteAndVerify(new TemporaryVoucherPage(driver,settings),"TemporaryVoucher","CollectionVouchers");}
}
