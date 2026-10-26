package EduPro.Components;

import EduPro.Bots.ElementActions;
import org.openqa.selenium.*;

public class CheckboxFields {
  private final WebDriver driver;

  public CheckboxFields(WebDriver driver) {
    this.driver = driver;
  }

  public boolean selectIfPresent(String label) {
    By by =
        By.xpath(
            "//fieldset[.//label[normalize-space(.)="
                + ElementActions.xpathLiteral(label)
                + "] or ./legend[normalize-space(.)="
                + ElementActions.xpathLiteral(label)
                + "]]//input[@type='checkbox']");
    for (WebElement input : driver.findElements(by)) {
      if (!input.findElement(By.xpath("./ancestor::fieldset[1]")).isDisplayed()) continue;
      if (!input.isEnabled()) throw new IllegalStateException("Checkbox is disabled: " + label);
      if (!input.isSelected())
        ((JavascriptExecutor) driver).executeScript("arguments[0].click()", input);
      return true;
    }
    return false;
  }
}
