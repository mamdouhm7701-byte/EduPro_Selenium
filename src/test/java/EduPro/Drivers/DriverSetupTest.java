package EduPro.Drivers;

import EduPro.Utilities.Settings;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.openqa.selenium.*;
import org.testng.Assert;
import org.testng.annotations.Test;

@Test(groups = "local")
public class DriverSetupTest {
  private <T> T fake(Class<T> type, java.lang.reflect.InvocationHandler handler) {
    return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler));
  }

  public void closesSessionWhenWindowSetupFailsWithoutLosingOriginalError() {
    var failure = new WebDriverException("resize failed");
    var closing = new WebDriverException("quit failed");
    AtomicInteger quits = new AtomicInteger();
    WebDriver.Window window =
        fake(
            WebDriver.Window.class,
            (p, m, a) -> {
              throw failure;
            });
    WebDriver.Options options =
        fake(WebDriver.Options.class, (p, m, a) -> m.getName().equals("window") ? window : null);
    WebDriver driver =
        fake(
            WebDriver.class,
            (p, m, a) -> {
              if (m.getName().equals("manage")) return options;
              if (m.getName().equals("quit")) {
                quits.incrementAndGet();
                throw closing;
              }
              return null;
            });
    Settings settings =
        new Settings(
            "http://localhost",
            "http://localhost/",
            "",
            "",
            "branch",
            "chrome",
            true,
            Duration.ofSeconds(1),
            "");
    var actual =
        Assert.expectThrows(
            WebDriverException.class, () -> WebDriverFactory.configure(driver, settings));
    Assert.assertSame(actual, failure);
    Assert.assertEquals(quits.get(), 1);
    Assert.assertEquals(actual.getSuppressed(), new Throwable[] {closing});
  }
}
