package EduPro.System_Modules.EmployeeMovements;
import EduPro.Bots.ElementActions;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;
/** Payroll is a calculation procedure and a results list, not a master-data CRUD form. */
public final class PayrollOverviewPage {
    private final WebDriver driver;
    private final Settings settings;
    private final ElementActions actions;
    public PayrollOverviewPage(WebDriver driver,Settings settings) {this.driver=driver;this.settings=settings;actions=new ElementActions(driver,settings);}
    public void openCalculation() {
        driver.get(settings.baseUrl()+"/#/calculateSalary");driver.navigate().refresh();
        actions.waits.visibleElement(By.cssSelector("div.v-select[name='employee']"));
    }
    public boolean hasEmployeeScope() {return actions.waits.visible(By.cssSelector("div.v-select[name='employee']"));}
    public boolean hasPeriodScope() {return actions.waits.visible(By.cssSelector("div.v-select[label-text='month']")) && actions.waits.visible(By.cssSelector("div.v-select[label-text='year']"));}
    public void openResults() {
        driver.get(settings.baseUrl()+"/#/salary/");driver.navigate().refresh();
        actions.waits.visibleElement(By.cssSelector("table thead"));actions.waits.settled();
    }
    public String columns() {return actions.waits.visibleElement(By.cssSelector("table thead")).getText();}
}
