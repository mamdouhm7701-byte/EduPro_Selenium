package TestSupport;

import EduPro.Bots.*;
import EduPro.Utilities.Settings;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.*;
import org.openqa.selenium.*;
import org.testng.Assert;
import org.testng.annotations.Test;

public class InteractionContractTest {
  @Test(groups = "local")
  public void interceptedClickIsRetriedBeforeSuccess() {
    AtomicInteger clicks = new AtomicInteger();
    WebElement element =
        (WebElement)
            Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] {WebElement.class},
                (proxy, method, args) ->
                    switch (method.getName()) {
                      case "isDisplayed", "isEnabled" -> true;
                      case "click" -> {
                        if (clicks.incrementAndGet() == 1)
                          throw new ElementClickInterceptedException("overlay");
                        yield null;
                      }
                      default -> null;
                    });
    WebDriver driver =
        (WebDriver)
            Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] {WebDriver.class, JavascriptExecutor.class, HasCapabilities.class},
                (proxy, method, args) ->
                    switch (method.getName()) {
                      case "findElements" ->
                          args[0].toString().contains("target") ? List.of(element) : List.of();
                      case "getCapabilities" ->
                          new ImmutableCapabilities("platformName", Platform.MAC);
                      default -> null;
                    });
    var settings =
        new Settings(
            "https://example.test",
            "https://example.test/api/",
            "",
            "",
            "",
            "chrome",
            true,
            Duration.ofSeconds(2),
            "");
    var actions = new ElementActions(driver, settings);
    actions.click(By.id("target"));
    Assert.assertEquals(clicks.get(), 2);
    Assert.assertEquals(actions.selectAll(), Keys.chord(Keys.COMMAND, "a"));
  }

  @Test(groups = "local")
  public void repeatedNavigationIsThrottled() {
    AtomicLong clock = new AtomicLong();
    AtomicInteger calls = new AtomicInteger();
    var repeat = new RepeatAction(Duration.ofSeconds(2), clock::get);
    Assert.assertTrue(repeat.run(calls::incrementAndGet));
    Assert.assertFalse(repeat.run(calls::incrementAndGet));
    clock.set(Duration.ofSeconds(2).toNanos());
    Assert.assertTrue(repeat.run(calls::incrementAndGet));
    Assert.assertEquals(calls.get(), 2);
  }
}
