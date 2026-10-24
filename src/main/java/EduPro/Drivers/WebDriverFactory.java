package EduPro.Drivers;

import EduPro.Utilities.Settings;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

public final class WebDriverFactory {
    private WebDriverFactory() {}
    public static WebDriver create(Settings settings) {
        WebDriver driver;
        if (settings.browser().equalsIgnoreCase("edge")) {
            EdgeOptions options = new EdgeOptions();
            if (settings.headless()) options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080", "--disable-notifications");
            driver = new EdgeDriver(options);
        } else if (settings.browser().equalsIgnoreCase("chrome")) {
            ChromeOptions options = new ChromeOptions();
            if (settings.headless()) options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080", "--disable-notifications");
            driver = new ChromeDriver(options);
        } else throw new IllegalArgumentException("Supported browsers: edge, chrome");
        driver.manage().window().setSize(new Dimension(1920,1080));
        driver.manage().timeouts().pageLoadTimeout(settings.timeout().multipliedBy(2));
        return driver;
    }
}
