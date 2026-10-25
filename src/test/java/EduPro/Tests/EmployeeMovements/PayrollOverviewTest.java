package EduPro.Tests.EmployeeMovements;
import EduPro.Tests.BaseTest;
import EduPro.System_Modules.EmployeeMovements.PayrollOverviewPage;
import org.testng.Assert;
import org.testng.annotations.Test;
import io.qameta.allure.Feature;
@Feature("احتساب الرواتب ومسير الرواتب — فحص العرض فقط")
public class PayrollOverviewTest extends BaseTest {
    @Test(groups="ui",description="عرض نطاق الموظف والفترة في شاشة احتساب الرواتب؛ لا ينفذ احتسابًا جماعيًا")
    public void calculationExposesEmployeeAndPeriodScopes() {
        var page=new PayrollOverviewPage(driver,settings);page.openCalculation();
        Assert.assertTrue(page.hasEmployeeScope());Assert.assertTrue(page.hasPeriodScope());
    }
    @Test(groups="ui",description="عرض أعمدة نتائج مسير الرواتب دون تعديل سجلات الموظفين")
    public void payrollResultsExposeEmployeeAndSalaryColumns() {
        var page=new PayrollOverviewPage(driver,settings);page.openResults();
        Assert.assertTrue(page.columns().contains("اسم الموظف"),"Employee identity column is required");
        Assert.assertTrue(page.columns().contains("الراتب"),"Salary results column is required");
    }
}
