package EduPro.Components;

import EduPro.Bots.ElementActions;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class StudentLookup {
  private final ElementActions actions;
  private final WebDriver driver;

  public StudentLookup(WebDriver driver, Settings settings) {
    this.driver = driver;
    actions = new ElementActions(driver, settings);
  }

  public void choose(String ownedName) {
    By input = By.id("autosuggest__input_ajax");
    By result =
        By.xpath(
            "//li[contains(@class,'autosuggest__results-item')][contains(normalize-space(.),"
                + ElementActions.xpathLiteral(ownedName)
                + ")]");
    long[] lastTyped = {0};
    actions.waits.until.until(
        d -> {
          try {
            var options =
                driver.findElements(result).stream().filter(WebElement::isDisplayed).toList();
            if (options.size() > 1)
              throw new IllegalStateException("Student lookup is ambiguous for this owned fixture");
            if (!options.isEmpty()) {
              options.getFirst().click();
              return true;
            }
            var fields =
                driver.findElements(input).stream().filter(WebElement::isDisplayed).toList();
            if (fields.isEmpty()) return false;
            // The Vue field can be replaced or cleared while its initial lookups finish.
            if (!ownedName.equals(fields.getFirst().getDomProperty("value"))
                || System.nanoTime() - lastTyped[0] > java.time.Duration.ofSeconds(3).toNanos()) {
              actions.type(input, ownedName);
              lastTyped[0] = System.nanoTime();
            }
            return false;
          } catch (StaleElementReferenceException
              | ElementNotInteractableException transientRender) {
            return false;
          }
        });
    actions.waits.settled();
  }
}
