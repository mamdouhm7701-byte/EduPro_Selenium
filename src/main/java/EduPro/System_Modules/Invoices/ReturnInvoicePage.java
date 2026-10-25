package EduPro.System_Modules.Invoices;
import EduPro.System_Modules.ServiceInvoicePage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;
public class ReturnInvoicePage extends ServiceInvoicePage {
    public ReturnInvoicePage(WebDriver driver,Settings settings) {super(driver,settings,"invoices","return/new","return/edit/{id}");}
}
