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
    By option =
        By.xpath(
            "//li[@role='option'][contains(normalize-space(.),"
                + ElementActions.xpathLiteral(selectedText)
                + ")]");
    actions.waits.until.until(
        d -> {
          try {
            var field =
                d.findElements(control).stream()
                    .filter(WebElement::isDisplayed)
                    .findFirst()
                    .orElse(null);
            if (field == null || !field.isEnabled()) return false;
            var options = d.findElements(option).stream().filter(WebElement::isDisplayed).toList();
            var exact =
                options.stream()
                    .filter(e -> e.getText().strip().replaceAll("\\s+", " ").equals(selectedText))
                    .toList();
            if (!exact.isEmpty()) options = exact;
            if (options.size() > 1)
              throw new IllegalStateException("Ambiguous option for field " + name);
            if (options.size() == 1) {
              options.getFirst().click();
              return true;
            }
            if (!selectedText.equals(field.getDomProperty("value")))
              actions.type(control, selectedText);
            else field.click();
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
