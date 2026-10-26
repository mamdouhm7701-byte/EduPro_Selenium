package EduPro.Components;

import EduPro.Bots.ElementActions;
import EduPro.Models.StockLine;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class StockLines {
  private final WebDriver driver;
  private final ElementActions actions;

  public StockLines(WebDriver driver, Settings settings) {
    this.driver = driver;
    actions = new ElementActions(driver, settings);
  }

  public void add(StockLine line) {
    By barcode =
        By.cssSelector(
            "input#filterCode,input:not(#autosuggest__input_ajax)[placeholder*='بحث'],input:not(#autosuggest__input_ajax)[placeholder*='Search']");
    if (!actions.waits.visible(barcode))
      throw new IllegalStateException(
          "This screen does not expose an item-entry control for a new document");
    actions.type(barcode, line.barcode());
    actions.waits.visibleElement(barcode).sendKeys(Keys.ENTER);
    By record =
        By.xpath(
            "//tbody/tr[contains(normalize-space(.),"
                + ElementActions.xpathLiteral(line.itemName())
                + ")]");
    actions.waits.visibleElement(record);
    quantity(line.stocktaking(), "1");
  }

  private By quantityInput(boolean stocktaking) {
    String header = ElementActions.xpathLiteral(stocktaking ? "الرصيد الفعلي" : "الكمية");
    return By.xpath(
        "//table[.//thead/tr/th[normalize-space(.)="
            + header
            + "]]//tbody/tr/td[count(ancestor::table/thead/tr/th[normalize-space(.)="
            + header
            + "]/preceding-sibling::th)+1]//input[@type='number']");
  }

  public String quantity(boolean stocktaking) {
    return actions.value(quantityInput(stocktaking));
  }

  public void quantity(boolean stocktaking, String value) {
    actions.type(quantityInput(stocktaking), value);
  }
}
