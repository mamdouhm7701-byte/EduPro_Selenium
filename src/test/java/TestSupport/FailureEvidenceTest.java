package TestSupport;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
import org.openqa.selenium.*;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.Test;
import org.testng.internal.TestResult;

public class FailureEvidenceTest {
  @Test(groups = "local")
  public void failedScriptDoesNotPreventOtherEvidence() {
    var scripts = new AtomicInteger();
    var screenshots = new AtomicInteger();
    var test = new BaseTest() {};
    test.driver =
        (WebDriver)
            Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] {WebDriver.class, JavascriptExecutor.class, TakesScreenshot.class},
                (proxy, method, args) ->
                    switch (method.getName()) {
                      case "executeScript" -> {
                        if (scripts.incrementAndGet() == 1)
                          throw new JavascriptException("diagnostic failed");
                        yield "[]";
                      }
                      case "getScreenshotAs" -> {
                        screenshots.incrementAndGet();
                        yield new byte[] {1, 2, 3};
                      }
                      default -> null;
                    });
    ITestResult result = TestResult.newEmptyTestResult();
    var original = new AssertionError("original test failure");
    result.setStatus(ITestResult.FAILURE);
    result.setThrowable(original);
    test.recordFailure(result);
    Assert.assertEquals(scripts.get(), 3);
    Assert.assertEquals(screenshots.get(), 1);
    Assert.assertSame(result.getThrowable(), original);
    Assert.assertEquals(original.getSuppressed().length, 1);
    test.recordFailure(result);
    Assert.assertEquals(screenshots.get(), 1, "Evidence must not be attached twice");
  }
}
