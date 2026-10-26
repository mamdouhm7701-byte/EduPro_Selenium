package EduPro.Bots;

import EduPro.Utilities.Settings;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WaitActions {
  private final WebDriver driver;
  public final WebDriverWait until;

  public WaitActions(WebDriver driver, Settings settings) {
    this.driver = driver;
    until = new WebDriverWait(driver, settings.timeout());
    until.ignoring(StaleElementReferenceException.class);
  }

  public boolean visible(By by) {
    return driver.findElements(by).stream()
        .anyMatch(
            e -> {
              try {
                return e.isDisplayed();
              } catch (StaleElementReferenceException ignored) {
                return false;
              }
            });
  }

  public WebElement visibleElement(By by) {
    return until.until(
        d -> d.findElements(by).stream().filter(WebElement::isDisplayed).findFirst().orElse(null));
  }

  public void settled() {
    until.until(
        d ->
            !visible(
                By.cssSelector(
                    ".loading-bg, .b-overlay, .spinner-border, .b-table-busy-slot,table[aria-busy='true'], .b-overlay-wrap > .position-absolute")));
  }
}
