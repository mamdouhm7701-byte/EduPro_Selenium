package EduPro.Components;

import EduPro.Bots.ElementActions;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class CashPayments {
  private final WebDriver driver;
  private final ElementActions actions;
  private final FormFields fields;

  public CashPayments(WebDriver driver, Settings settings) {
    this.driver = driver;
    actions = new ElementActions(driver, settings);
    fields = new FormFields(driver, settings);
  }

  public void add(String safe, String amount) {
    fields.select("safeName", safe);
    WebElement select = actions.waits.visibleElement(By.cssSelector(".v-select[name='safeName']"));
    WebElement row =
        select.findElement(
            By.xpath("./ancestor::div[contains(concat(' ',@class,' '),' row ')][1]"));
    WebElement value =
        row.findElements(By.cssSelector("input[name='value']")).stream()
            .filter(WebElement::isDisplayed)
            .findFirst()
            .orElseThrow();
    value.sendKeys(Keys.chord(Keys.CONTROL, "a"), amount);
    WebElement add =
        row.findElements(By.cssSelector("button.btn-icon")).stream()
            .filter(WebElement::isDisplayed)
            .filter(WebElement::isEnabled)
            .findFirst()
            .orElseThrow();
    add.click();
    actions.waits.until.until(
        d ->
            d.findElements(By.cssSelector("tbody tr")).stream()
                .anyMatch(e -> e.isDisplayed() && e.getText().contains(safe)));
  }
}
