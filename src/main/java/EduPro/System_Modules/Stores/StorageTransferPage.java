package EduPro.System_Modules.Stores;

import EduPro.System_Modules.StockDocumentPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

public class StorageTransferPage extends StockDocumentPage {
  public StorageTransferPage(WebDriver driver, Settings settings) {
    super(
        driver,
        settings,
        "storage-transfer/",
        "storage-transfer/new",
        "storage-transfer/edit/{id}");
  }
}
