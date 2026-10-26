package TestSupport;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.openqa.selenium.TimeoutException;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.TestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class RetryMetricsTest {
  @Test(groups = "local")
  public void retriesPreserveFirstAttemptAndParameterIdentity() throws Exception {
    String previousLimit = System.getProperty("edupro.retryCount");
    String previousDirectory = System.getProperty("allure.results.directory");
    Path directory = Files.createTempDirectory(Path.of("target"), "retry-contract-");
    try {
      System.setProperty("edupro.retryCount", "1");
      System.setProperty(
          "allure.results.directory", directory.resolve("allure-results").toString());
      Probe.attempts.clear();
      TestNG runner = new TestNG();
      runner.setUseDefaultListeners(false);
      // Synthetic failures validate retry policy; do not publish them as application failures.
      runner.setListenersToSkipFromBeingWiredInViaServiceLoaders(
          "io.qameta.allure.testng.AllureTestNg");
      runner.setTestClasses(new Class<?>[] {Probe.class});
      runner.setGroups("probe");
      runner.setOutputDirectory(directory.resolve("testng").toString());
      runner.run();
      var metrics = ApiSession.JSON.readTree(directory.resolve("attempt-metrics.json").toFile());
      Assert.assertEquals(metrics.path("cases").asInt(), 6);
      Assert.assertEquals(metrics.path("firstAttemptPassed").asInt(), 1);
      Assert.assertEquals(metrics.path("retryAttempts").asInt(), 2);
      Assert.assertEquals(metrics.path("flakyRecovered").asInt(), 2);
      Assert.assertTrue(runner.hasFailure(), "Retries must not hide permanent failures");
    } finally {
      restore("edupro.retryCount", previousLimit);
      restore("allure.results.directory", previousDirectory);
    }
  }

  private static void restore(String key, String value) {
    if (value == null) System.clearProperty(key);
    else System.setProperty(key, value);
  }

  public static class Probe {
    static final Map<String, Integer> attempts = new ConcurrentHashMap<>();

    @DataProvider(name = "identities")
    public Object[][] identities() {
      return new Object[][] {{"A"}, {"B"}};
    }

    @Test(
        groups = {"probe", "retry-safe"},
        dataProvider = "identities")
    public void transientRead(String identity) {
      if (attempts.merge(identity, 1, Integer::sum) == 1)
        throw new TimeoutException("Synthetic wait");
    }

    @Test(groups = {"probe", "retry-safe"})
    public void permanentAssertion() {
      throw new AssertionError("Synthetic business assertion");
    }

    @Test(groups = "probe")
    public void unsafeWriteTimeout() {
      throw new TimeoutException("Must not retry writes");
    }

    @Test(groups = "probe")
    public void blocked() {
      throw new SkipException("Synthetic blocked case");
    }

    @Test(groups = "probe")
    public void firstPass() {}
  }
}
