package EduPro.System_Modules.Invoices;

import EduPro.System_Modules.FilteredListPage;
import EduPro.Utilities.Settings;
import io.qameta.allure.Step;
import org.openqa.selenium.*;

public final class DeservedFeeFiltersPage extends FilteredListPage {
  public enum Status {
    ALL,
    NEW,
    PARTIAL,
    FULL,
    CLOSED
  }

  public DeservedFeeFiltersPage(WebDriver driver, Settings settings) {
    super(driver, settings, "deservedFees/");
  }

  @Step("اختيار حالة التحويل {status}")
  public void status(Status status) {
    By button =
        By.cssSelector(
            ".filter-section .gb-package .btn-group button:nth-child("
                + (status.ordinal() + 1)
                + ")");
    if (driver.findElements(button).isEmpty()) filters.show();
    actions.click(button);
    actions.waits.until.until(
        d -> actions.waits.visibleElement(button).getDomAttribute("class").contains("btnActive"));
    io.qameta.allure.Allure.addAttachment(
        "حالة التحويل المختارة في الفلتر", actions.waits.visibleElement(button).getText());
    actions.waits.settled();
  }
}
