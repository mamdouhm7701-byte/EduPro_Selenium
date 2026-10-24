package EduPro.Tests.GeneralCodes;

import EduPro.System_Modules.GeneralCodes.IncomePage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الإيرادات")
public class IncomeTest extends MasterScenarioTest {
    @Test(groups="ui", description="الإيرادات — إضافة سجل مستقل والتحقق من حفظه")
    public void addIncome() { addAndVerify(new IncomePage(driver,settings),"Income","Incomes"); }

    @Test(groups="ui", description="الإيرادات — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
    public void editIncome() { editAndVerify(new IncomePage(driver,settings),"Income","Incomes"); }

    @Test(groups="ui", description="الإيرادات — حذف سجل مجهز للحالة والتحقق من غيابه")
    public void deleteIncome() { deleteAndVerify(new IncomePage(driver,settings),"Income","Incomes"); }
}
