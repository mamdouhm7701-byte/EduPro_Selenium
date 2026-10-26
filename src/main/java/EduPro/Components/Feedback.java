package EduPro.Components;

import EduPro.Bots.ElementActions;
import EduPro.Utilities.BrowserScript;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class Feedback {
  private final WebDriver driver;
  private final ElementActions actions;

  public Feedback(WebDriver driver, Settings settings) {
    this.driver = driver;
    actions = new ElementActions(driver, settings);
  }

  /** Observe the actual UI notification before clicking, including short-lived toasts. */
  public void performAndAwaitSuccess(Runnable operation) {
    ((JavascriptExecutor) driver).executeScript(BrowserScript.source("observe-feedback.js"));
    try {
      operation.run();
      awaitSuccess();
    } finally {
      ((JavascriptExecutor) driver).executeScript("window.__eduproFeedbackObserver?.disconnect()");
    }
  }

  private void awaitSuccess() {
    actions.waits.until.until(
        d -> {
          Object rejection =
              ((JavascriptExecutor) d)
                  .executeScript(
                      "return window.__eduproFeedback?.error ? window.__eduproFeedback.text : null");
          if (rejection != null)
            throw new IllegalStateException("Application rejected save: " + rejection);
          return Boolean.TRUE.equals(
              ((JavascriptExecutor) d)
                  .executeScript("return window.__eduproFeedback?.success === true"));
        });
    io.qameta.allure.Allure.addAttachment(
        "إشعار النتيجة من الواجهة",
        String.valueOf(
            ((JavascriptExecutor) driver).executeScript("return window.__eduproFeedback.text")));
    dismiss();
    actions.waits.settled();
  }

  public void confirmDelete() {
    performAndAwaitSuccess(() -> actions.click(By.cssSelector(".swal2-confirm")));
  }

  public void cancelDelete() {
    actions.click(By.cssSelector(".swal2-cancel"));
    actions.waits.until.until(d -> !actions.waits.visible(By.cssSelector(".swal2-container")));
  }

  public void dismiss() {
    actions.waits.until.until(
        d -> {
          if (!actions.waits.visible(By.cssSelector(".swal2-container"))) return true;
          try {
            d.findElements(By.cssSelector(".swal2-confirm")).stream()
                .filter(WebElement::isDisplayed)
                .filter(WebElement::isEnabled)
                .findFirst()
                .ifPresent(WebElement::click);
          } catch (StaleElementReferenceException | ElementClickInterceptedException ignored) {
          }
          return false;
        });
  }
}
