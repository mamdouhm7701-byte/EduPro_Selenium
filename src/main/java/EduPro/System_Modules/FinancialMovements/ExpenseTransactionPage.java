package EduPro.System_Modules.FinancialMovements;

import EduPro.System_Modules.CashDocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class ExpenseTransactionPage extends CashDocumentPage {
  public ExpenseTransactionPage(WebDriver driver, Settings settings) {
    super(
        driver,
        settings,
        "expense-transactions/",
        "expense-transactions/new",
        "expense-transactions/edit/{id}");
  }
}
