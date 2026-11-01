package EduPro.Drivers;

import EduPro.Utilities.Settings;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

public final class WebDriverFactory {
  private WebDriverFactory() {}

  public static MutableCapabilities options(Settings settings) {
    if (settings.browser().equalsIgnoreCase("edge")) {
      EdgeOptions options = new EdgeOptions();
      if (settings.headless()) options.addArguments("--headless=new");
      options.addArguments("--window-size=1920,1080", "--disable-notifications");
      if (Boolean.getBoolean("edupro.linuxContainer"))
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
      return options;
    } else if (settings.browser().equalsIgnoreCase("chrome")) {
      ChromeOptions options = new ChromeOptions();
      if (settings.headless()) options.addArguments("--headless=new");
      options.addArguments("--window-size=1920,1080", "--disable-notifications");
      if (Boolean.getBoolean("edupro.linuxContainer"))
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
      return options;
    } else throw new IllegalArgumentException("Supported browsers: edge, chrome");
  }

  public static WebDriver create(Settings settings) {
    var options = options(settings);
    var endpoint = settings.remoteEndpoint();
    WebDriver driver;
    if (endpoint != null) {
      try {
        driver = new RemoteWebDriver(endpoint.toURL(), options);
      } catch (java.net.MalformedURLException invalid) {
        throw new IllegalArgumentException("Invalid Selenium Grid endpoint", invalid);
      }
    } else if (options instanceof EdgeOptions edge) driver = new EdgeDriver(edge);
    else driver = new ChromeDriver((ChromeOptions) options);
    return configure(driver, settings);
  }

  static WebDriver configure(WebDriver driver, Settings settings) {
    try {
      driver.manage().window().setSize(new Dimension(1920, 1080));
      driver.manage().timeouts().pageLoadTimeout(settings.timeout().multipliedBy(2));
      return driver;
    } catch (RuntimeException | Error failure) {
      try {
        driver.quit();
      } catch (RuntimeException | Error closing) {
        failure.addSuppressed(closing);
      }
      throw failure;
    }
  }
}
