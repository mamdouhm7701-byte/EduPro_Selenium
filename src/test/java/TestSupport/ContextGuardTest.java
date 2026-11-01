package TestSupport;

import EduPro.Models.WorkContext;
import EduPro.Utilities.Settings;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class ContextGuardTest {
  @DataProvider
  public Object[][] changedContexts() {
    return new Object[][] {{"74", "2026/2027"}, {"73", "2025"}, {null, null}};
  }

  @Test(groups = "local", dataProvider = "changedContexts")
  public void blocksEveryTransportOperationAfterContextChanges(
      String changedBranch, String changedYear) {
    var branch = new AtomicReference<>("73");
    var year = new AtomicReference<>("2026/2027");
    WebDriver driver =
        (WebDriver)
            Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {WebDriver.class, JavascriptExecutor.class},
                (proxy, method, arguments) -> {
                  if (!method.getName().equals("executeScript"))
                    throw new UnsupportedOperationException(method.getName());
                  String script = (String) arguments[0];
                  if (script.contains("@ACCESS_TOKEN")) return "test-token";
                  if (script.contains("@BRANCH_ID")) return branch.get();
                  if (script.contains("@CURRENT_YEAR")) return year.get();
                  throw new IllegalArgumentException(script);
                });
    var settings =
        new Settings(
            "http://127.0.0.1",
            "http://127.0.0.1:1/",
            "",
            "",
            "test",
            "edge",
            true,
            Duration.ofSeconds(1),
            "");
    var context =
        new WorkContext(
            "test",
            73,
            "2026/2027",
            "2026/2027",
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2027, 12, 31));
    var session = new ApiSession(driver, settings, context);
    branch.set(changedBranch);
    year.set(changedYear);
    for (Runnable request :
        java.util.List.<Runnable>of(
            () -> session.get("Students"),
            () -> session.create("Students", Map.of()),
            () -> session.delete("Students/1"))) {
      var failure = Assert.expectThrows(IllegalStateException.class, request::run);
      Assert.assertTrue(
          failure.getMessage().contains("Browser context changed"),
          "Must fail before sending network traffic");
    }
  }
}
