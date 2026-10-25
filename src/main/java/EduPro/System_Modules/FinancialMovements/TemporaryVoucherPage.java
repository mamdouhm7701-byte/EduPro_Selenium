package EduPro.System_Modules.FinancialMovements;
import EduPro.System_Modules.DocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;
public class TemporaryVoucherPage extends DocumentPage {
    public TemporaryVoucherPage(WebDriver driver,Settings settings) {super(driver,settings,"tempFinancial-transactions/","tempFinancial-transactions/new","tempFinancial-transactions/edit/{id}");}
}
