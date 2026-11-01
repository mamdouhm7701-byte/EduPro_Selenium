package EduPro.System_Modules;

import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public abstract class EntityPage extends MasterPage {
  protected EntityPage(WebDriver driver, Settings settings, String route) {
    super(driver, settings, route, "//form");
  }

  @Override
  public void beginAdd() {
    // Guardian list also marks Excel import as "new"; distinguish the record-create action.
    By create = By.xpath("//button[@data-action-type='new'][normalize-space()='إضافة']");
    By name = formName;
    var repeat = new EduPro.Bots.RepeatAction(java.time.Duration.ofSeconds(2));
    actions.waits.until.until(
        d -> {
          if (actions.waits.visible(name)) return true;
          repeat.run(
              () -> {
                try {
                  var buttons =
                      d.findElements(create).stream()
                          .filter(WebElement::isDisplayed)
                          .filter(WebElement::isEnabled)
                          .toList();
                  if (!buttons.isEmpty()) {
                    buttons.getFirst().click();
                  }
                } catch (StaleElementReferenceException
                    | ElementClickInterceptedException transientNavigation) {
                  // Next poll retries navigation after rendering settles.
                }
              });
          return false;
        });
    awaitForm();
  }

  @Override
  protected void awaitForm() {
    actions.waits.visibleElement(formName);
    actions.waits.until.until(d -> !d.findElements(saveButton).isEmpty());
    actions.waits.settled();
  }

  @Override
  public void closeWithoutSaving() {
    // A same-document hash navigation preserves the observer installed for cancellation.
    // The scenario performs its independent refresh only after inspecting that observer.
    driver.navigate().to(settings.baseUrl() + "/#/" + route);
    actions.waits.visibleElement(CREATE_BUTTON);
    actions.waits.visibleElement(By.cssSelector("table tbody"));
    actions.waits.settled();
  }
}
