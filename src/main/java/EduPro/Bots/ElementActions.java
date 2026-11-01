package EduPro.Bots;

import EduPro.Utilities.BrowserScript;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class ElementActions {
  private final WebDriver driver;
  public final WaitActions waits;

  public ElementActions(WebDriver driver, Settings settings) {
    this.driver = driver;
    waits = new WaitActions(driver, settings);
  }

  public void click(By by) {
    click(
        () ->
            driver.findElements(by).stream()
                .filter(WebElement::isEnabled)
                .peek(this::scrollIntoView)
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElse(null));
  }

  /** Re-resolves nested controls after a stale render or an intercepted, undispatched click. */
  public void click(java.util.function.Supplier<WebElement> target) {
    waits.settled();
    waits.until.until(
        d -> {
          try {
            WebElement element = target.get();
            if (element == null || !element.isEnabled()) return false;
            scrollIntoView(element);
            if (!element.isDisplayed()) return false;
            element.click();
            return true;
          } catch (ElementClickInterceptedException overlay) {
            // Interception happens before dispatch. Wait and retry the unperformed click.
            return false;
          } catch (ElementNotInteractableException | StaleElementReferenceException e) {
            return false;
          }
        });
  }

  public void scrollIntoView(WebElement element) {
    ((JavascriptExecutor) driver)
        .executeScript(
            BrowserScript.source("scroll-into-viewport.js"), element, !element.isDisplayed());
  }

  /** Native keyboard activation avoids a moving button losing mouseup when a select blurs. */
  public void activateButton(By by) {
    waits.settled();
    WebElement button =
        waits.until.until(
            d ->
                d.findElements(by).stream()
                    .filter(WebElement::isDisplayed)
                    .filter(WebElement::isEnabled)
                    .findFirst()
                    .orElse(null));
    if (!button.getTagName().equalsIgnoreCase("button"))
      throw new IllegalArgumentException("Keyboard activation requires a button");
    button.sendKeys(Keys.SPACE);
  }

  public void type(By by, String value) {
    waits.until.until(
        d -> {
          try {
            WebElement element =
                d.findElements(by).stream()
                    .filter(WebElement::isDisplayed)
                    .filter(WebElement::isEnabled)
                    .findFirst()
                    .orElse(null);
            if (element == null) return false;
            ((JavascriptExecutor) driver)
                .executeScript(
                    "arguments[0].scrollIntoView({block:'center',inline:'nearest'});", element);
            if (element.getDomAttribute("readonly") != null) {
              element.click(); // Some search controls release their anti-autofill readonly flag on
              // focus.
              if (element.getDomAttribute("readonly") != null) return false;
            }
            if (value == null || value.isEmpty()) element.sendKeys(selectAll(), Keys.BACK_SPACE);
            else element.sendKeys(selectAll(), value);
            return true;
          } catch (StaleElementReferenceException | ElementNotInteractableException e) {
            return false;
          }
        });
  }

  public String value(By by) {
    return waits.visibleElement(by).getDomProperty("value");
  }

  public String selectAll() {
    Platform platform =
        driver instanceof HasCapabilities remote
            ? remote.getCapabilities().getPlatformName()
            : Platform.getCurrent();
    return Keys.chord(
        platform != null && platform.is(Platform.MAC) ? Keys.COMMAND : Keys.CONTROL, "a");
  }

  public static String xpathLiteral(String text) {
    if (!text.contains("'")) return "'" + text + "'";
    if (!text.contains("\"")) return "\"" + text + "\"";
    return "concat('" + text.replace("'", "',\"'\",'") + "')";
  }
}
