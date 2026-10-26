package EduPro.System_Modules.FinancialMovements;

import EduPro.System_Modules.CashDocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class CollectionVoucherPage extends CashDocumentPage {
  public CollectionVoucherPage(WebDriver driver, Settings settings) {
    super(
        driver,
        settings,
        "collection-transactions/",
        "collection-transactions/new",
        "collection-transactions/edit/{id}");
  }
}
