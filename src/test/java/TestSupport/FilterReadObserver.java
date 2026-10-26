package TestSupport;

import EduPro.Utilities.BrowserScript;
import io.qameta.allure.Allure;
import org.openqa.selenium.*;

/**
 * Observe filter GETs and their response order; never retain headers, tokens or response bodies.
 */
public final class FilterReadObserver {
  private final WebDriver driver;

  public FilterReadObserver(WebDriver driver, String endpoint) {
    this.driver = driver;
    ((JavascriptExecutor) driver)
        .executeScript(BrowserScript.source("observe-filter-reads.js"), endpoint);
  }

  public void attach() {
    try {
      Allure.addAttachment(
          "طلبات الفلتر وترتيب وصولها دون محتوى الاستجابات",
          String.valueOf(
              ((JavascriptExecutor) driver)
                  .executeScript("return JSON.stringify(window.__eduproFilterReads||null)")));
    } catch (WebDriverException unavailable) {
      Allure.addAttachment("دليل الفلتر غير متاح", unavailable.getClass().getSimpleName());
    }
  }
}
