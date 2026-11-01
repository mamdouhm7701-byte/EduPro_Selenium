package EduPro.System_Modules;

import EduPro.Utilities.Settings;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.openqa.selenium.*;
import org.testng.Assert;
import org.testng.annotations.Test;

@Test(groups = "local")
public class MasterValidationTest {
  private static <T> T fake(
      Class<T> type, java.lang.reflect.InvocationHandler handler, Class<?>... extra) {
    var types = new ArrayList<Class<?>>();
    types.add(type);
    types.addAll(List.of(extra));
    return type.cast(
        Proxy.newProxyInstance(type.getClassLoader(), types.toArray(Class<?>[]::new), handler));
  }

  private MasterPage page(boolean ownMessage, boolean red, AtomicInteger interactions) {
    WebElement error =
        fake(
            WebElement.class,
            (p, m, a) ->
                switch (m.getName()) {
                  case "isDisplayed" -> true;
                  case "getText" -> "Required service fee";
                  default -> null;
                });
    WebElement container =
        fake(
            WebElement.class,
            (p, m, a) ->
                m.getName().equals("findElements")
                    ? (ownMessage ? List.of(error) : List.of())
                    : null);
    WebElement field =
        fake(
            WebElement.class,
            (p, m, a) ->
                switch (m.getName()) {
                  case "isDisplayed" -> true;
                  case "getDomProperty" -> "validationMessage".equals(a[0]) ? "" : null;
                  case "findElements" -> List.of(container);
                  case "sendKeys", "click" -> {
                    interactions.incrementAndGet();
                    yield null;
                  }
                  default -> null;
                });
    WebDriver driver =
        fake(
            WebDriver.class,
            (p, m, a) -> {
              if (m.getName().equals("executeScript")) return red;
              if (m.getName().equals("findElements")) {
                String by = a[0].toString();
                if (by.contains("self::input")) return List.of(field);
                if (by.contains("//tbody/tr")) return List.of(field);
                if (by.contains(".text-danger"))
                  return List.of(error); // unrelated error remains visible
                return List.of();
              }
              return null;
            },
            JavascriptExecutor.class);
    Settings settings =
        new Settings(
            "http://localhost",
            "http://localhost/",
            "",
            "",
            "branch",
            "chrome",
            true,
            Duration.ofMillis(red ? 1600 : 100),
            "");
    return new MasterPage(driver, settings, "services") {};
  }

  public void ignoresAnotherFieldsErrorAndGenericPopup() {
    Assert.expectThrows(
        TimeoutException.class,
        () -> page(false, false, new AtomicInteger()).validationMessages("serviceFees"));
  }

  public void acceptsTargetFieldSemanticMessage() {
    Assert.assertEquals(
        page(true, false, new AtomicInteger()).validationMessages("serviceFees"),
        List.of("Required service fee"));
  }

  public void acceptsStableRedTargetWithoutText() {
    Assert.assertTrue(
        page(false, true, new AtomicInteger()).validationMessages("serviceFees").isEmpty());
  }

  public void passivePresenceWaitDoesNotIssueAnotherSearch() {
    AtomicInteger interactions = new AtomicInteger();
    page(false, false, interactions).awaitNamesVisible(Set.of("owned"));
    Assert.assertEquals(interactions.get(), 0);
  }

  public void entityCancellationNavigatesToListWithoutRefreshingObserverAway() {
    var destinations = new ArrayList<String>();
    AtomicInteger refreshes = new AtomicInteger();
    WebDriver.Navigation navigation =
        fake(
            WebDriver.Navigation.class,
            (p, m, a) -> {
              if (m.getName().equals("to")) destinations.add(a[0].toString());
              if (m.getName().equals("refresh")) refreshes.incrementAndGet();
              return null;
            });
    WebElement ready =
        fake(WebElement.class, (p, m, a) -> m.getName().equals("isDisplayed") ? true : null);
    WebDriver driver =
        fake(
            WebDriver.class,
            (p, m, a) -> {
              if (m.getName().equals("navigate")) return navigation;
              if (m.getName().equals("findElements")) {
                String selector = a[0].toString();
                return selector.contains("data-action-type") || selector.contains("table tbody")
                    ? List.of(ready)
                    : List.of();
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
            Duration.ofMillis(100),
            "");
    new EntityPage(driver, settings, "students/") {}.closeWithoutSaving();
    Assert.assertEquals(destinations, List.of("http://localhost/#/students/"));
    Assert.assertEquals(refreshes.get(), 0);
  }
}
