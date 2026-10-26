package TestSupport;

import EduPro.Drivers.WebDriverFactory;
import EduPro.Models.WorkContext;
import EduPro.System_Modules.Login.LoginPage;
import EduPro.System_Modules.Login.SessionContextPage;
import EduPro.Utilities.BrowserScript;
import EduPro.Utilities.Settings;
import io.qameta.allure.Allure;
import io.qameta.allure.testng.AllureTestNg;
import java.io.ByteArrayInputStream;
import org.openqa.selenium.*;
import org.testng.ITestResult;
import org.testng.annotations.*;

@Listeners({AllureTestNg.class, TestSupport.CaseDocumentationListener.class})
public abstract class BaseTest {
  protected WebDriver driver;
  protected Settings settings;
  protected WorkContext context;

  @BeforeClass(alwaysRun = true)
  public void openSession() {
    settings = Settings.load();
    settings.requireCredentials();
    driver = WebDriverFactory.create(settings);
    try {
      new LoginPage(driver, settings).login(settings.username(), settings.password());
      context = new SessionContextPage(driver, settings).prepare(settings.branch());
      Allure.addAttachment("سياق العمل", context.toString());
    } catch (RuntimeException | AssertionError e) {
      try {
        captureFailure();
      } catch (RuntimeException diagnostic) {
        e.addSuppressed(diagnostic);
      } finally {
        try {
          driver.quit();
        } catch (RuntimeException closing) {
          e.addSuppressed(closing);
        } finally {
          driver = null;
        }
      }
      throw e;
    }
  }

  @AfterMethod(alwaysRun = true)
  public void recordFailure(ITestResult result) {
    if (Boolean.TRUE.equals(result.getAttribute("edupro.failureCaptured"))) return;
    if (!result.isSuccess()) {
      result.setAttribute("edupro.failureCaptured", true);
      Allure.addAttachment(
          "لماذا توقفت الحالة؟", TestSupport.FailureExplanation.explain(result.getThrowable()));
      try {
        captureFailure();
      } catch (RuntimeException diagnostic) {
        if (result.getThrowable() != null) result.getThrowable().addSuppressed(diagnostic);
      }
    }
  }

  private void captureFailure() {
    if (driver instanceof JavascriptExecutor script) {
      Object fields = script.executeScript(BrowserScript.source("capture-field-locators.js"));
      Allure.addAttachment("بيانات محددات الحقول", String.valueOf(fields));
      Object buttons = script.executeScript(BrowserScript.source("capture-owned-row-actions.js"));
      Allure.addAttachment("محددات إجراءات السجلات المملوكة", String.valueOf(buttons));
      Object validation = script.executeScript(BrowserScript.source("capture-validation-state.js"));
      Allure.addAttachment("تحقق النموذج ومراقب الحفظ", String.valueOf(validation));
    }
    if (driver instanceof TakesScreenshot shot)
      Allure.addAttachment(
          "صورة الفشل",
          "image/png",
          new ByteArrayInputStream(shot.getScreenshotAs(OutputType.BYTES)),
          "png");
  }

  @AfterClass(alwaysRun = true)
  public void closeSession() {
    if (driver != null) {
      driver.quit();
      driver = null;
    }
  }
}
