package TestSupport;

import EduPro.Utilities.BrowserScript;
import java.time.Duration;
import java.util.Map;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Observes owned saves conservatively; uncertainty must retain fixture recovery evidence. */
public final class SaveObserver {
  private final WebDriver driver;

  public SaveObserver(WebDriver driver) {
    this.driver = driver;
  }

  public void watch(Map<String, Object> identity) {
    BrowserScript.execute(driver, "save-observer.js", identity);
  }

  private int number(String field) {
    return ((Number)
            ((JavascriptExecutor) driver)
                .executeScript("return window.__eduproCapture?.[arguments[0]] || 0", field))
        .intValue();
  }

  public int peekId() {
    return ((Number) BrowserScript.execute(driver, "save-observer-resolved-id.js")).intValue();
  }

  public int ownedResponseStatus() {
    return number("status");
  }

  public boolean definitelyUnwritten() {
    return Boolean.TRUE.equals(BrowserScript.execute(driver, "save-observer-unwritten.js"));
  }

  public void awaitUnwritten(Duration timeout) {
    new WebDriverWait(driver, timeout)
        .withMessage("Cannot prove that this action completed without saving an owned record")
        .until(d -> definitelyUnwritten());
  }

  public String diagnostics() {
    return String.valueOf(
        ((JavascriptExecutor) driver)
            .executeScript("return JSON.stringify(window.__eduproCapture || null)"));
  }

  public int savedId() {
    return new WebDriverWait(driver, Duration.ofSeconds(25))
        .until(
            d -> {
              if (Boolean.TRUE.equals(
                  ((JavascriptExecutor) driver)
                      .executeScript("return (window.__eduproCapture?.savedIds?.length || 0) > 1")))
                throw new IllegalStateException(
                    "Multiple owned records were saved; recovery evidence retained");
              if (number("pendingWrites") > 0) return null;
              int id = peekId();
              return id > 0 ? id : null;
            });
  }

  public int savedId(OwnedRecords records, OwnedRecord record) {
    try {
      return savedId();
    } catch (RuntimeException failure) {
      records.retainUnresolvedWrites(record);
      throw failure;
    }
  }

  public void awaitSuccessfulResponse() {
    new WebDriverWait(driver, Duration.ofSeconds(25))
        .until(
            d -> {
              int status = ownedResponseStatus();
              if (status >= 400)
                throw new IllegalStateException(
                    "Owned save request was rejected with HTTP " + status);
              return status >= 200 && status < 300;
            });
  }
}
