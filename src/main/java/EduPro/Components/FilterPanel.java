package EduPro.Components;

import EduPro.Bots.ElementActions;
import EduPro.Utilities.Settings;
import io.qameta.allure.Step;
import java.time.*;
import org.openqa.selenium.*;

/** Native controls only: changing a filter never writes application state with JavaScript. */
public final class FilterPanel {
  private final WebDriver driver;
  private final ElementActions actions;
  private final FormFields fields;

  public FilterPanel(WebDriver driver, Settings settings) {
    this.driver = driver;
    actions = new ElementActions(driver, settings);
    fields = new FormFields(driver, settings);
  }

  @Step("إظهار لوحة الفلاتر")
  public void show() {
    By panel = By.cssSelector(".filter-section");
    if (!actions.waits.visible(panel)) actions.click(By.cssSelector("button.btn-filter"));
    actions.waits.visibleElement(panel);
  }

  @Step("تحديد الفلتر النصي {field} بالقيمة {value}")
  public void text(String field, String value) {
    fields.type(field, value);
    By control =
        By.xpath(
            "//*[self::input or self::textarea][@id="
                + ElementActions.xpathLiteral(field)
                + " or @name="
                + ElementActions.xpathLiteral(field)
                + "]");
    actions.waits.visibleElement(control).sendKeys(Keys.ENTER);
    actions.waits.settled();
  }

  @Step("تحديد فلتر القائمة {field} بالقيمة {value}")
  public void choice(String field, String value) {
    fields.select(field, value);
    actions.waits.settled();
  }

  @Step("تحديد التاريخ {field} إلى {value} من التقويم")
  public void date(String field, LocalDate value) {
    String name = ElementActions.xpathLiteral(field);
    By opener =
        By.xpath(
            "//*[@name="
                + name
                + "][contains(@class,'b-form-datepicker')]//button | //input[@name="
                + name
                + "]/ancestor::*[contains(@class,'b-form-datepicker')][1]//button");
    actions.click(opener);
    By grid = By.cssSelector(".b-calendar-grid[data-month]");
    for (int attempt = 0; attempt < 36; attempt++) {
      String current = actions.waits.visibleElement(grid).getDomAttribute("data-month");
      YearMonth month = YearMonth.parse(current), target = YearMonth.from(value);
      if (month.equals(target)) break;
      String label = month.isAfter(target) ? "Previous month" : "Next month";
      actions.click(By.cssSelector(".b-calendar button[aria-label='" + label + "']"));
      actions.waits.until.until(
          d -> !actions.waits.visibleElement(grid).getDomAttribute("data-month").equals(current));
      if (attempt == 35)
        throw new IllegalArgumentException("Calendar navigation exceeded 36 months");
    }
    actions.click(
        By.cssSelector(".b-calendar [data-date='" + value + "']:not([aria-disabled='true']) span"));
    actions.waits.until.until(
        d ->
            d.findElements(By.cssSelector("input[name='" + field + "']")).stream()
                .anyMatch(e -> value.toString().equals(e.getDomProperty("value"))));
    actions.waits.settled();
  }
}
