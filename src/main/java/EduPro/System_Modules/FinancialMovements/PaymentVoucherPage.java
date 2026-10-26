package EduPro.System_Modules.FinancialMovements;

import EduPro.System_Modules.CashDocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class PaymentVoucherPage extends CashDocumentPage {
  public PaymentVoucherPage(WebDriver driver, Settings settings) {
    super(
        driver,
        settings,
        "payment-transactions/",
        "payment-transactions/new",
        "payment-transactions/edit/{id}");
  }
}
