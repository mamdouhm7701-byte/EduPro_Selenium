package EduPro.Components;

import EduPro.Utilities.Settings;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.openqa.selenium.*;
import org.testng.Assert;
import org.testng.annotations.Test;

@Test(groups = "local")
public class CoreInteractionTest {
  private Settings settings() {
    return new Settings(
        "http://localhost",
        "http://localhost/",
        "",
        "",
        "branch",
        "chrome",
        true,
        Duration.ofMillis(100),
        "");
  }

  @SuppressWarnings("unchecked")
  private static <T> T fake(
      Class<T> type, java.lang.reflect.InvocationHandler handler, Class<?>... extra) {
    var types = new ArrayList<Class<?>>();
    types.add(type);
    types.addAll(List.of(extra));
    return (T)
        Proxy.newProxyInstance(type.getClassLoader(), types.toArray(Class<?>[]::new), handler);
  }

  public void selectsOnlyRequestedDropdownEvenWhenAnotherListIsOpen() {
    var scrolled = new java.util.concurrent.atomic.AtomicBoolean();
    AtomicInteger selected = new AtomicInteger(),
        wrong = new AtomicInteger(),
        opened = new AtomicInteger();
    WebElement option =
        fake(
            WebElement.class,
            (p, m, a) ->
                switch (m.getName()) {
                  case "isDisplayed" -> true;
                  case "getText" -> "42 - Owned fixture";
                  case "click" -> {
                    Assert.assertTrue(
                        scrolled.get(), "Expose the option above sticky form controls first");
                    selected.incrementAndGet();
                    yield null;
                  }
                  default -> null;
                });
    WebElement unrelated =
        fake(
            WebElement.class,
            (p, m, a) ->
                switch (m.getName()) {
                  case "isDisplayed" -> true;
                  case "getText" -> "Owned fixture";
                  case "click" -> {
                    wrong.incrementAndGet();
                    yield null;
                  }
                  default -> null;
                });
    WebElement field =
        fake(
            WebElement.class,
            (p, m, a) ->
                switch (m.getName()) {
                  case "isDisplayed", "isEnabled" -> true;
                  case "getDomAttribute" -> "aria-controls".equals(a[0]) ? "target-list" : null;
                  case "click" -> {
                    opened.incrementAndGet();
                    yield null;
                  }
                  default -> null;
                });
    WebElement list =
        fake(
            WebElement.class,
            (p, m, a) -> m.getName().equals("findElements") ? List.of(option) : null);
    WebDriver driver =
        fake(
            WebDriver.class,
            (p, m, a) -> {
              if (m.getName().equals("executeScript")) {
                Object[] arguments = (Object[]) a[1];
                if (arguments.length > 0 && arguments[0] == option) scrolled.set(true);
              }
              if (m.getName().equals("findElements")) {
                String by = a[0].toString();
                if (by.equals("By.id: target-list")) return List.of(list);
                if (by.contains("vs__search")) return List.of(field);
                if (by.contains("role='option'")) return List.of(unrelated);
                return List.of();
              }
              return null;
            },
            JavascriptExecutor.class);
    new FormFields(driver, settings()).select("student", "Owned fixture");
    Assert.assertEquals(opened.get(), 1, "Open requested dropdown first");
    Assert.assertEquals(selected.get(), 1);
    Assert.assertEquals(wrong.get(), 0);
  }

  public void exactMatchingRejectsSubstringAndAcceptsWholeDecoratedValue() {
    Assert.assertFalse(
        FormFields.matchesLabel("Special Owned fixture extra", "Owned fixture", false));
    Assert.assertTrue(FormFields.matchesLabel("42 - Owned fixture", "Owned fixture", false));
    Assert.assertTrue(FormFields.matchesLabel("42 - Owned fixture", "42", false));
    Assert.assertFalse(FormFields.matchesLabel("142 - Owned fixture", "42", false));
    Assert.assertTrue(
        FormFields.matchesLabel("Special Owned fixture extra", "Owned fixture", true));
  }

  public void validationActivatesOnlyVisibleButtonOnceWithoutMouseDispatch() {
    AtomicInteger activations = new AtomicInteger();
    WebElement hidden =
        fake(
            WebElement.class,
            (p, m, a) -> {
              if (m.getName().equals("isDisplayed")) return false;
              throw new AssertionError("Hidden form control must not be activated");
            });
    WebElement button =
        fake(
            WebElement.class,
            (p, m, a) ->
                switch (m.getName()) {
                  case "isDisplayed", "isEnabled" -> true;
                  case "getTagName" -> "button";
                  case "sendKeys" -> {
                    Assert.assertEquals(((CharSequence[]) a[0])[0], Keys.SPACE);
                    activations.incrementAndGet();
                    yield null;
                  }
                  case "click" ->
                      throw new AssertionError("A moving button must use keyboard activation");
                  default -> null;
                });
    WebDriver driver =
        fake(
            WebDriver.class,
            (p, m, a) ->
                m.getName().equals("findElements") && a[0].toString().contains("save")
                    ? List.of(hidden, button)
                    : List.of());
    new EduPro.Bots.ElementActions(driver, settings()).activateButton(By.id("save"));
    Assert.assertEquals(activations.get(), 1);
  }

  public void feedbackCleanupPreservesOriginalFailure() {
    RuntimeException original = new IllegalStateException("operation failed"),
        cleanup = new WebDriverException("disconnected");
    AtomicInteger scripts = new AtomicInteger();
    WebDriver driver =
        fake(
            WebDriver.class,
            (p, m, a) -> {
              if (m.getName().equals("executeScript") && scripts.incrementAndGet() > 1)
                throw cleanup;
              return null;
            },
            JavascriptExecutor.class);
    RuntimeException actual =
        Assert.expectThrows(
            RuntimeException.class,
            () ->
                new Feedback(driver, settings())
                    .performAndAwaitSuccess(
                        () -> {
                          throw original;
                        }));
    Assert.assertSame(actual, original);
    Assert.assertEquals(actual.getSuppressed(), new Throwable[] {cleanup});
  }
}
