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
    waits.settled();
    waits.until.until(
        d -> {
          try {
            WebElement element =
                d.findElements(by).stream()
                    .filter(WebElement::isEnabled)
                    .sorted(java.util.Comparator.comparing(WebElement::isDisplayed).reversed())
                    .findFirst()
                    .orElse(null);
            if (element == null) return false;
            ((JavascriptExecutor) driver)
                .executeScript(
                    BrowserScript.source("scroll-into-viewport.js"),
                    element,
                    !element.isDisplayed());
            if (!element.isDisplayed()) return false;
            element.click();
            return true;
          } catch (ElementNotInteractableException | StaleElementReferenceException e) {
            return false;
          }
        });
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
            if (value == null || value.isEmpty())
              element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            else element.sendKeys(Keys.chord(Keys.CONTROL, "a"), value);
            return true;
          } catch (StaleElementReferenceException | ElementNotInteractableException e) {
            return false;
          }
        });
  }

  public String value(By by) {
    return waits.visibleElement(by).getDomProperty("value");
  }

  public static String xpathLiteral(String text) {
    if (!text.contains("'")) return "'" + text + "'";
    if (!text.contains("\"")) return "\"" + text + "\"";
    return "concat('" + text.replace("'", "',\"'\",'") + "')";
  }
}
