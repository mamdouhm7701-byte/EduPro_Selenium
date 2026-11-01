package TestSupport;

import EduPro.Models.MasterData;
import EduPro.Models.WorkContext;
import EduPro.System_Modules.MasterPage;
import EduPro.Utilities.BrowserScript;
import EduPro.Utilities.Settings;
import com.sun.net.httpserver.HttpServer;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.time.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.openqa.selenium.*;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class CancellationContractTest {
  @DataProvider(name = "cancelOutcomes")
  public Object[][] cancelOutcomes() {
    return new Object[][] {{"no-write", true}, {"pending-write", false}, {"lost-hooks", false}};
  }

  @Test(groups = "local", dataProvider = "cancelOutcomes")
  public void cancellationUsesPostActionProof(String outcome, boolean definitelyUnwritten)
      throws Exception {
    var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/Banks",
        exchange -> {
          byte[] body = "[]".getBytes(java.nio.charset.StandardCharsets.UTF_8);
          exchange.sendResponseHeaders(200, body.length);
          exchange.getResponseBody().write(body);
          exchange.close();
        });
    server.start();
    try {
      var cancelled = new AtomicBoolean();
      WebDriver driver =
          (WebDriver)
              Proxy.newProxyInstance(
                  getClass().getClassLoader(),
                  new Class<?>[] {WebDriver.class, JavascriptExecutor.class},
                  (proxy, method, args) -> {
                    if (!method.getName().equals("executeScript")) return null;
                    String script = (String) args[0];
                    if (script.contains("@ACCESS_TOKEN")) return "synthetic-local-test";
                    if (script.contains("@BRANCH_ID")) return "1";
                    if (script.contains("@CURRENT_YEAR")) return "2026/2027";
                    if (script.equals(BrowserScript.source("save-observer-unwritten.js"))) {
                      Assert.assertTrue(
                          cancelled.get(), "No-write proof must follow the cancellation action");
                      return definitelyUnwritten;
                    }
                    return null;
                  });
      var settings =
          new Settings(
              "http://127.0.0.1",
              "http://127.0.0.1:" + server.getAddress().getPort() + "/",
              "",
              "",
              "test",
              "chrome",
              true,
              Duration.ofMillis(100),
              "");
      var context =
          new WorkContext(
              "test",
              1,
              "2026/2027",
              "2026/2027",
              LocalDate.of(2026, 1, 1),
              LocalDate.of(2027, 12, 31));
      Path directory = Files.createTempDirectory(Path.of("target"), "cancellation-contract-");
      Path journal = directory.resolve(outcome + ".json");
      var constructor = OwnedRecords.class.getDeclaredConstructor(ApiSession.class, Path.class);
      constructor.setAccessible(true);
      var records = constructor.newInstance(new ApiSession(driver, settings, context), journal);
      var page =
          new MasterPage(driver, settings, "banks") {
            @Override
            public void open() {}

            @Override
            public void beginAdd() {}

            @Override
            public void fill(MasterData data) {}

            @Override
            public void closeWithoutSaving() {
              cancelled.set(true);
            }

            @Override
            public boolean containsExact(String name) {
              return false;
            }
          };
      var scenario = new MasterScenarioTest() {};
      scenario.driver = driver;
      scenario.settings = settings;
      scenario.context = context;
      scenario.fixtures = records;
      if (definitelyUnwritten) {
        scenario.cancelAddAndVerify(page, "Bank", "Banks");
        Assert.assertEquals(records.remainingCount(), 0);
        records.close();
        Assert.assertFalse(Files.exists(journal));
      } else {
        Assert.expectThrows(
            TimeoutException.class, () -> scenario.cancelAddAndVerify(page, "Bank", "Banks"));
        // A list read can still be empty while an unexpected cancellation save is in flight.
        Assert.assertEquals(records.remainingCount(), 1);
        Assert.expectThrows(AssertionError.class, records::close);
        Assert.assertTrue(Files.exists(journal));
        Assert.assertTrue(
            ApiSession.JSON
                .readTree(journal.toFile())
                .path("records")
                .get(0)
                .path("uncertain")
                .asBoolean());
        Assert.assertTrue(
            ApiSession.JSON
                .readTree(journal.toFile())
                .path("records")
                .get(0)
                .path("unresolvedWrites")
                .asBoolean());
      }
    } finally {
      server.stop(0);
    }
  }
}
