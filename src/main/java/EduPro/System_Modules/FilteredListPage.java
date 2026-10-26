package EduPro.System_Modules;

import EduPro.Bots.ElementActions;
import EduPro.Components.FilterPanel;
import EduPro.Utilities.Settings;
import java.util.*;
import org.openqa.selenium.*;

public class FilteredListPage {
  protected final WebDriver driver;
  protected final ElementActions actions;
  private final Settings settings;
  private final String route;
  public final FilterPanel filters;

  public FilteredListPage(WebDriver driver, Settings settings, String route) {
    this.driver = driver;
    this.settings = settings;
    this.route = route;
    actions = new ElementActions(driver, settings);
    filters = new FilterPanel(driver, settings);
  }

  public void open() {
    driver.get(settings.baseUrl() + "/#/" + route);
    driver.navigate().refresh();
    actions.waits.visibleElement(By.cssSelector("table tbody"));
    actions.waits.settled();
  }

  public Set<String> visibleCodes() {
    var codes = new LinkedHashSet<String>();
    for (var row : driver.findElements(By.cssSelector("table tbody tr")))
      if (row.isDisplayed()) {
        var cells = row.findElements(By.cssSelector("td:not([colspan])"));
        if (cells.size() > 1) codes.add(cells.getFirst().getText().strip());
      }
    return codes;
  }

  public void awaitCodes(Set<String> present, Set<String> absent) {
    awaitResult(
        actual -> actual.containsAll(present) && absent.stream().noneMatch(actual::contains));
  }

  public void awaitExactCodes(Set<String> expected) {
    awaitResult(expected::equals);
  }

  public void awaitTexts(Set<String> present, Set<String> absent) {
    actions.waits.until.until(
        d -> {
          String text =
              d.findElements(By.cssSelector("table tbody tr")).stream()
                  .filter(WebElement::isDisplayed)
                  .map(WebElement::getText)
                  .collect(java.util.stream.Collectors.joining("\n"));
          return present.stream().allMatch(text::contains)
              && absent.stream().noneMatch(text::contains);
        });
  }

  private void awaitResult(java.util.function.Predicate<Set<String>> matches) {
    long[] stable = {0};
    actions.waits.until.until(
        d -> {
          var actual = visibleCodes();
          if (!matches.test(actual)) {
            stable[0] = 0;
            return false;
          }
          if (stable[0] == 0) stable[0] = System.nanoTime();
          return System.nanoTime() - stable[0] >= java.time.Duration.ofSeconds(1).toNanos();
        });
  }
}
