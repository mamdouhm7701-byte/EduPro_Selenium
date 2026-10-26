package EduPro.Components;

import EduPro.Bots.ElementActions;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class ServiceLines {
  private final ElementActions actions;

  public ServiceLines(WebDriver driver, Settings settings) {
    actions = new ElementActions(driver, settings);
  }

  public void choose(String ownedService) {
    By input = By.cssSelector(".service-feature .v-select input.vs__search");
    actions.click(input);
    actions.type(input, ownedService);
    actions.click(
        By.xpath(
            "//li[@role='option'][contains(normalize-space(.),"
                + ElementActions.xpathLiteral(ownedService)
                + ")]"));
  }

  private By notesInput() {
    return By.cssSelector(".service-feature input[type='text']");
  }

  public void notes(String value) {
    actions.type(notesInput(), value);
  }

  public String notes() {
    return actions.value(notesInput());
  }
}
