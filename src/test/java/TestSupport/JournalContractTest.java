package TestSupport;

import EduPro.Models.WorkContext;
import EduPro.Utilities.Settings;
import com.sun.net.httpserver.HttpServer;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.time.*;
import org.openqa.selenium.*;
import org.testng.Assert;
import org.testng.annotations.Test;

public class JournalContractTest {
  @Test(groups = "local")
  public void completedJournalIsDeletedAndUncertainJournalSurvives() throws Exception {
    var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/Banks",
        exchange -> {
          byte[] bytes = "[]".getBytes(java.nio.charset.StandardCharsets.UTF_8);
          exchange.sendResponseHeaders(200, bytes.length);
          exchange.getResponseBody().write(bytes);
          exchange.close();
        });
    server.start();
    Path directory = Files.createTempDirectory(Path.of("target"), "journal-contract-");
    try {
      WebDriver driver =
          (WebDriver)
              Proxy.newProxyInstance(
                  getClass().getClassLoader(),
                  new Class[] {WebDriver.class, JavascriptExecutor.class},
                  (proxy, method, args) -> {
                    String script = (String) args[0];
                    if (script.contains("@ACCESS_TOKEN")) return "synthetic-local-test";
                    if (script.contains("@BRANCH_ID")) return "1";
                    return "2026/2027";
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
              Duration.ofSeconds(2),
              "");
      var context =
          new WorkContext(
              "test",
              1,
              "2026/2027",
              "2026/2027",
              LocalDate.of(2026, 1, 1),
              LocalDate.of(2027, 12, 31));
      var api = new ApiSession(driver, settings, context);
      var constructor = OwnedRecords.class.getDeclaredConstructor(ApiSession.class, Path.class);
      constructor.setAccessible(true);
      Path completePath = directory.resolve("complete.json");
      var complete = constructor.newInstance(api, completePath);
      complete.reserve("Banks", "not-written");
      Assert.assertTrue(Files.exists(completePath));
      complete.close();
      Assert.assertFalse(Files.exists(completePath));
      Path uncertainPath = directory.resolve("uncertain.json");
      var uncertain = constructor.newInstance(api, uncertainPath);
      var record = uncertain.reserve("Banks", "uncertain");
      uncertain.retainUncertainSave(record);
      Assert.expectThrows(AssertionError.class, uncertain::close);
      Assert.assertTrue(Files.exists(uncertainPath));
      Assert.assertEquals(
          ApiSession.JSON.readTree(uncertainPath.toFile()).path("records").size(), 1);
    } finally {
      server.stop(0);
    }
  }
}
