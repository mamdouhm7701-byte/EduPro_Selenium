package EduPro.Tests.GeneralCodes;

import EduPro.System_Modules.GeneralCodes.DriverPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("السائقون")
public class DriverTest extends MasterScenarioTest {
    @Test(groups="ui", description="السائقون — إضافة سجل مستقل والتحقق من حفظه")
    public void addDriver() { addAndVerify(new DriverPage(driver,settings),"Driver","Drivers"); }

    @Test(groups="ui", description="السائقون — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
    public void editDriver() { editAndVerify(new DriverPage(driver,settings),"Driver","Drivers"); }

    @Test(groups="ui", description="السائقون — حذف سجل مجهز للحالة والتحقق من غيابه")
    public void deleteDriver() { deleteAndVerify(new DriverPage(driver,settings),"Driver","Drivers"); }
}
