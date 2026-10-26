package EduPro.System_Modules.Login;

import EduPro.Bots.ElementActions;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class LoginPage {
  private final WebDriver driver;
  private final Settings settings;
  private final ElementActions actions;

  public LoginPage(WebDriver driver, Settings settings) {
    this.driver = driver;
    this.settings = settings;
    actions = new ElementActions(driver, settings);
  }

  public void login(String username, String password) {
    driver.get(settings.baseUrl() + "/#/login");
    actions.waits.visibleElement(By.id("login-email"));
    if (actions.waits.visible(By.cssSelector(".swal2-confirm")))
      actions.click(By.cssSelector(".swal2-confirm"));
    actions.type(By.id("login-email"), username);
    actions.type(By.cssSelector("input[type='password']"), password);
    actions.click(By.xpath("//button[normalize-space()='تسجيل الدخول']"));
    actions.waits.until.until(
        d ->
            !d.getCurrentUrl().contains("/login")
                && actions.waits.visible(By.cssSelector("nav .content-header-title")));
    actions.waits.settled();
  }
}
