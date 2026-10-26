package EduPro.System_Modules.GeneralCodes;

import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.Settings;
import org.openqa.selenium.WebDriver;

/** Page Object for طرق الدفع; common list/form behavior lives in focused components. */
public class PaymentMethodPage extends MasterPage {
  public PaymentMethodPage(WebDriver driver, Settings settings) {
    super(driver, settings, "payment-methods");
  }
}
