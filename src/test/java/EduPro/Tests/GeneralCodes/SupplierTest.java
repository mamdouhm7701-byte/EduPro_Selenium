package EduPro.Tests.GeneralCodes;

import EduPro.System_Modules.GeneralCodes.SupplierPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("الموردون")
public class SupplierTest extends MasterScenarioTest {
    @Test(groups="ui", description="الموردون — إضافة سجل مستقل والتحقق من حفظه")
    public void addSupplier() { addAndVerify(new SupplierPage(driver,settings),"Supplier","Suppliers"); }

    @Test(groups="ui", description="الموردون — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
    public void editSupplier() { editAndVerify(new SupplierPage(driver,settings),"Supplier","Suppliers"); }

    @Test(groups="ui", description="الموردون — حذف سجل مجهز للحالة والتحقق من غيابه")
    public void deleteSupplier() { deleteAndVerify(new SupplierPage(driver,settings),"Supplier","Suppliers"); }
}
