package EduPro.Components;

import EduPro.Bots.ElementActions;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class RecordList {
  private final WebDriver driver;
  private final ElementActions actions;

  public RecordList(WebDriver driver, Settings settings) {
    this.driver = driver;
    actions = new ElementActions(driver, settings);
  }

  public void search(String text) {
    if (!driver.findElements(row(text)).isEmpty()) return;
    try {
      new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(3))
          .until(d -> !d.findElements(row(text)).isEmpty());
      return;
    } catch (TimeoutException notOnInitialPage) {
      /* Search if the owned record is outside the loaded page. */
    }
    applySearch(text);
  }

  public void applySearch(String text) {
    By generic = By.cssSelector("input[placeholder*='بحث'],input[placeholder*='Search']");
    By specific = By.cssSelector("input#studentName,input#employeeName,input#arabicName");
    By filter = By.cssSelector("button.btn-filter");
    long[] lastClick = {0};
    By search =
        actions.waits.until.until(
            d -> {
              if (actions.waits.visible(generic)) return generic;
              if (actions.waits.visible(specific)) return specific;
              if (actions.waits.visible(filter)
                  && System.nanoTime() - lastClick[0] > java.time.Duration.ofSeconds(2).toNanos()) {
                actions.click(filter);
                lastClick[0] = System.nanoTime();
              }
              return null;
            });
    actions.type(search, text);
    // The shared table debounces filtering for700ms; wait for a retained query, not a transient
    // keystroke.
    long[] stableSince = {0}, lastInput = {System.nanoTime()};
    int[] attempts = {1};
    actions.waits.until.until(
        d -> {
          if (!actions.value(search).equals(text)) {
            stableSince[0] = 0;
            // A late component mount may replace the input and lose the first query. Re-enter only
            // a read-only filter.
            if (System.nanoTime() - lastInput[0] >= java.time.Duration.ofSeconds(1).toNanos()) {
              actions.type(search, text);
              lastInput[0] = System.nanoTime();
              attempts[0]++;
            }
            return false;
          }
          if (stableSince[0] == 0) stableSince[0] = System.nanoTime();
          return System.nanoTime() - stableSince[0] >= java.time.Duration.ofMillis(800).toNanos();
        });
    io.qameta.allure.Allure.addAttachment(
        "ثبات نص البحث قبل فحص النتائج",
        "القيمة=" + actions.value(search) + "؛ مرات إدخال فلتر العرض=" + attempts[0]);
    actions.waits.settled();
    if (search.equals(specific)) {
      actions.waits.visibleElement(search).sendKeys(Keys.ENTER);
      actions.waits.settled();
    }
  }

  public void expectEmpty() {
    actions.waits.until.until(
        d ->
            d.findElements(By.cssSelector("table tbody tr")).stream()
                .filter(WebElement::isDisplayed)
                .noneMatch(r -> r.findElements(By.cssSelector("td:not([colspan])")).size() > 1));
  }

  public long visibleRecordCount() {
    return driver.findElements(By.cssSelector("table tbody tr")).stream()
        .filter(WebElement::isDisplayed)
        .filter(r -> r.findElements(By.cssSelector("td:not([colspan])")).size() > 1)
        .count();
  }

  private String identity(String text) {
    return "td[normalize-space(.)="
        + ElementActions.xpathLiteral(text)
        + " or starts-with(normalize-space(.),"
        + ElementActions.xpathLiteral(text + " - ")
        + ")]";
  }

  private By row(String text) {
    return By.xpath("//tbody/tr[" + identity(text) + "]");
  }

  public boolean containsExact(String text) {
    return !driver.findElements(row(text)).isEmpty();
  }

  public boolean waitForExact(String text) {
    search(text);
    actions.waits.visibleElement(row(text));
    return true;
  }

  public void editExact(String text) {
    search(text);
    actions.click(By.xpath("//tbody/tr[" + identity(text) + "]//button[@data-action-type='edit']"));
  }

  public void deleteExact(String text) {
    search(text);
    By target = By.xpath("//tbody/tr[" + identity(text) + "]//button[@data-action-type='delete']");
    long[] lastClick = {0};
    actions.waits.until.until(
        d -> {
          if (actions.waits.visible(By.cssSelector(".swal2-popup .swal2-cancel"))) return true;
          if (actions.waits.visible(By.cssSelector(".swal2-icon-error,.swal2-icon-success")))
            throw new IllegalStateException(
                "Expected cancellable delete confirmation: "
                    + actions.waits.visibleElement(By.cssSelector(".swal2-popup")).getText());
          if (actions.waits.visible(By.cssSelector(".swal2-popup"))) return false;
          if (System.nanoTime() - lastClick[0] >= java.time.Duration.ofSeconds(2).toNanos()) {
            actions.click(target);
            lastClick[0] = System.nanoTime();
          }
          return false;
        });
  }
}
