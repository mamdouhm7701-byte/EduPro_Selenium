package EduPro.Tests.GeneralCodes;

import EduPro.System_Modules.GeneralCodes.PaymentMethodPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("طرق الدفع")
public class PaymentMethodTest extends MasterScenarioTest {
    @Test(groups="ui", description="طرق الدفع — إضافة سجل مستقل والتحقق من حفظه")
    public void addPaymentMethod() { addAndVerify(new PaymentMethodPage(driver,settings),"PaymentMethod","PaymentMethods"); }

    @Test(groups="ui", description="طرق الدفع — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
    public void editPaymentMethod() { editAndVerify(new PaymentMethodPage(driver,settings),"PaymentMethod","PaymentMethods"); }

    @Test(groups="ui", description="طرق الدفع — حذف سجل مجهز للحالة والتحقق من غيابه")
    public void deletePaymentMethod() { deleteAndVerify(new PaymentMethodPage(driver,settings),"PaymentMethod","PaymentMethods"); }
}
