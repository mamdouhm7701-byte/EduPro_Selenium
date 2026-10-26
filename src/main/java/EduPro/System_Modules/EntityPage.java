package EduPro.System_Modules;

import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public abstract class EntityPage extends MasterPage {
  protected EntityPage(WebDriver driver, Settings settings, String route) {
    super(driver, settings, route);
  }

  @Override
  public void beginAdd() {
    By create = CREATE_BUTTON;
    By name = By.cssSelector("form input#arabicName,form input[name='arabicName']");
    long[] lastClick = {0};
    actions.waits.until.until(
        d -> {
          if (actions.waits.visible(name)) return true;
          if (System.nanoTime() - lastClick[0] > java.time.Duration.ofSeconds(2).toNanos()) {
            try {
              var buttons =
                  d.findElements(create).stream()
                      .filter(WebElement::isDisplayed)
                      .filter(WebElement::isEnabled)
                      .toList();
              if (!buttons.isEmpty()) {
                buttons.getFirst().click();
                lastClick[0] = System.nanoTime();
              }
            } catch (StaleElementReferenceException
                | ElementClickInterceptedException transientNavigation) {
              return false;
            }
          }
          return false;
        });
    awaitForm();
  }

  @Override
  protected void awaitForm() {
    actions.waits.visibleElement(ARABIC_NAME);
    actions.waits.until.until(
        d -> !d.findElements(By.cssSelector("button[data-action-type='save']")).isEmpty());
    actions.waits.settled();
  }

  @Override
  public void closeWithoutSaving() {
    open();
  }
}
