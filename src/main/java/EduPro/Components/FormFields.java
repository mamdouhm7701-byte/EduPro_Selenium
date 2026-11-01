package EduPro.Components;

import EduPro.Bots.ElementActions;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class FormFields {
  private final WebDriver driver;
  private final ElementActions actions;
  private final String root;

  public FormFields(WebDriver driver, Settings settings) {
    this(driver, settings, "");
  }

  public FormFields(WebDriver driver, Settings settings, String root) {
    this.root = root;
    this.driver = driver;
    actions = new ElementActions(driver, settings);
  }

  private By scoped(String expression) {
    return By.xpath(
        java.util.Arrays.stream(expression.split(" \\| "))
            .map(part -> root + part)
            .collect(java.util.stream.Collectors.joining(" | ")));
  }

  private By input(String name) {
    String literal = ElementActions.xpathLiteral(name);
    return scoped(
        "//*[self::input or self::textarea][@name="
            + literal
            + " or @id="
            + literal
            + "] | //fieldset[@name="
            + literal
            + " or @label-text="
            + literal
            + "]//input[not(@type='hidden')]");
  }

  public void type(String name, String value) {
    actions.type(input(name), value);
  }

  public void blur(String name) {
    actions.waits.visibleElement(input(name)).sendKeys(Keys.TAB);
  }

  public String read(String name) {
    return actions.value(input(name));
  }

  public void select(String name, String exactText) {
    select(name, exactText, false);
  }

  /** Explicit opt-in for a screen whose option label requires partial matching. */
  public void selectContaining(String name, String text) {
    select(name, text, true);
  }

  private static String normalized(String text) {
    return text.replace('\u00a0', ' ').strip().replaceAll("\\s+", " ");
  }

  static boolean matchesLabel(String label, String expected, boolean partial) {
    String actual = normalized(label);
    if (partial) return actual.contains(expected);
    if (actual.equals(expected)) return true;
    // EduPro lookup labels decorate complete values with a code separated by " - ".
    return java.util.Arrays.stream(actual.split(" - ", -1)).anyMatch(expected::equals);
  }

  private java.util.List<WebElement> optionsFor(WebElement field) {
    String ids = field.getDomAttribute("aria-controls");
    if (ids == null || ids.isBlank()) ids = field.getDomAttribute("aria-owns");
    if (ids != null && !ids.isBlank()) {
      var result = new java.util.ArrayList<WebElement>();
      for (String id : ids.strip().split("\\s+"))
        for (WebElement list : driver.findElements(By.id(id)))
          result.addAll(list.findElements(By.cssSelector("[role='option']")));
      return result;
    }
    return field
        .findElement(By.xpath("./ancestor::div[contains(concat(' ',@class,' '),' v-select ')][1]"))
        .findElements(By.cssSelector("[role='option']"));
  }

  private void select(String name, String exactText, boolean partial) {
    exactText = exactText.replace('\u00a0', ' ').strip().replaceAll("\\s+", " ");
    String literal = ElementActions.xpathLiteral(name);
    By control =
        scoped(
            "//div[contains(concat(' ',@class,' '),' v-select ')][@name="
                + literal
                + " or @label-text="
                + literal
                + "]//input[contains(@class,'vs__search')] | //fieldset[@name="
                + literal
                + "]//div[contains(@class,'v-select')]//input[contains(@class,'vs__search')] | //label[@for="
                + literal
                + "]/following-sibling::fieldset//div[contains(@class,'v-select')]//input[contains(@class,'vs__search')]");
    String selectedText = exactText;
    if (selectedText.isEmpty()) throw new IllegalArgumentException("An option label is required");
    actions.click(control);
    actions.waits.until.until(
        d -> {
          try {
            var field =
                d.findElements(control).stream()
                    .filter(WebElement::isDisplayed)
                    .findFirst()
                    .orElse(null);
            if (field == null || !field.isEnabled()) return false;
            var options =
                optionsFor(field).stream()
                    .filter(WebElement::isDisplayed)
                    .filter(e -> matchesLabel(e.getText(), selectedText, partial))
                    .toList();
            var exact =
                options.stream().filter(e -> normalized(e.getText()).equals(selectedText)).toList();
            if (!exact.isEmpty()) options = exact;
            if (options.size() > 1)
              throw new IllegalStateException("Ambiguous option for field " + name);
            if (options.size() == 1) {
              actions.scrollIntoView(options.getFirst());
              options.getFirst().click();
              return true;
            }
            if (!selectedText.equals(field.getDomProperty("value")))
              actions.type(control, selectedText);
            return false;
          } catch (StaleElementReferenceException | ElementNotInteractableException rendering) {
            return false;
          }
        });
  }

  public void date(String name, java.time.LocalDate date) {
    String expected = date.format(java.time.format.DateTimeFormatter.ofPattern("yyyy/MM/dd"));
    var repeatInput = new EduPro.Bots.RepeatAction(java.time.Duration.ofSeconds(2));
    try {
      actions.waits.until.until(
          d -> {
            var element = actions.waits.visibleElement(input(name));
            String value = element.getDomProperty("value");
            if (EduPro.Utilities.DateValues.represents(value, date)) return true;
            repeatInput.run(
                () -> {
                  type(name, expected);
                  actions.waits.visibleElement(input(name)).sendKeys(Keys.TAB, Keys.ESCAPE);
                });
            return false;
          });
    } catch (TimeoutException failure) {
      String actual = read(name);
      io.qameta.allure.Allure.addAttachment(
          "قيمة التاريخ الفعلية عند انتهاء الانتظار",
          name
              + " expected="
              + date
              + " actual=["
              + actual
              + "] codePoints="
              + actual.codePoints().mapToObj(Integer::toHexString).toList());
      throw failure;
    }
  }
}
