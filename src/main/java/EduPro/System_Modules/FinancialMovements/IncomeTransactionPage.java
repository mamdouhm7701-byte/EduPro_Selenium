package EduPro.System_Modules.FinancialMovements;

import EduPro.System_Modules.CashDocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class IncomeTransactionPage extends CashDocumentPage {
  public IncomeTransactionPage(WebDriver driver, Settings settings) {
    super(
        driver,
        settings,
        "income-transactions/",
        "income-transactions/new",
        "income-transactions/edit/{id}");
  }
}
