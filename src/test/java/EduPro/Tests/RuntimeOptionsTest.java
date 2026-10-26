package EduPro.Tests;

import EduPro.Drivers.WebDriverFactory;
import EduPro.Utilities.Settings;
import java.time.Duration;
import org.testng.Assert;
import org.testng.annotations.Test;

public class RuntimeOptionsTest {
  private Settings settings(String browser, boolean headless, String remote) {
    return new Settings(
        "https://demo.eduprosys.net",
        "https://api.eduprosys.net/api/",
        "",
        "",
        "الفنطاس",
        browser,
        headless,
        Duration.ofSeconds(25),
        remote);
  }

  @Test(groups = "local")
  public void localHeadlessEdgeHasHeadlessArgument() {
    var c = WebDriverFactory.options(settings("edge", true, ""));
    Assert.assertEquals(c.getBrowserName(), "MicrosoftEdge");
    Assert.assertTrue(c.getCapability("ms:edgeOptions").toString().contains("--headless=new"));
  }

  @Test(groups = "local")
  public void headedChromeHasNoHeadlessArgument() {
    var c = WebDriverFactory.options(settings("chrome", false, ""));
    Assert.assertEquals(c.getBrowserName(), "chrome");
    Assert.assertFalse(c.getCapability("goog:chromeOptions").toString().contains("--headless"));
  }

  @Test(groups = "local", expectedExceptions = IllegalArgumentException.class)
  public void unsupportedBrowserFailsBeforeStartingSession() {
    WebDriverFactory.options(settings("unsupported", true, ""));
  }

  @Test(groups = "local")
  public void remoteHubPathIsPreserved() {
    Assert.assertEquals(
        settings("edge", true, "https://grid.example.test/wd/hub").remoteEndpoint().toString(),
        "https://grid.example.test/wd/hub");
  }

  @Test(groups = "local", expectedExceptions = IllegalArgumentException.class)
  public void remoteUrlNeedsHttpScheme() {
    settings("edge", true, "file:///tmp/grid").remoteEndpoint();
  }

  @Test(groups = "local", expectedExceptions = IllegalArgumentException.class)
  public void remoteUrlNeedsHost() {
    settings("edge", true, "http:///missing").remoteEndpoint();
  }
}
