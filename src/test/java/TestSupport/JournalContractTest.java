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
  public void uncapturedFeesForSameStudentUseIndependentLineIdentity() throws Exception {
    var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    var studentName = new java.util.concurrent.atomic.AtomicReference<String>("");
    var feeName = new java.util.concurrent.atomic.AtomicReference<String>("");
    server.createContext(
        "/",
        exchange -> {
          String path = exchange.getRequestURI().getPath();
          Object body =
              switch (path) {
                case "/Students/1" ->
                    java.util.Map.of(
                        "id", 1, "arabicName", studentName.get(), "englishName", studentName.get());
                case "/DeservedFees" ->
                    java.util.List.of(
                        java.util.Map.of(
                            "id", 9, "studentNameAr", "unrelated", "studentNameEn", "unrelated"),
                        java.util.Map.of(
                            "id",
                            10,
                            "studentNameAr",
                            studentName.get(),
                            "studentNameEn",
                            studentName.get()),
                        java.util.Map.of(
                            "id",
                            11,
                            "studentNameAr",
                            studentName.get(),
                            "studentNameEn",
                            studentName.get()));
                case "/DeservedFees/10", "/DeservedFees/11" ->
                    java.util.Map.of(
                        "id",
                        path.endsWith("10") ? 10 : 11,
                        "studentId",
                        1,
                        "invoiceLines",
                        java.util.List.of(
                            java.util.Map.of(
                                "notes", path.endsWith("10") ? "another-fee" : feeName.get())));
                default -> throw new IllegalStateException("Unexpected request: " + path);
              };
          byte[] bytes = ApiSession.JSON.writeValueAsBytes(body);
          exchange.sendResponseHeaders(200, bytes.length);
          exchange.getResponseBody().write(bytes);
          exchange.close();
        });
    server.start();
    try {
      Path directory = Files.createTempDirectory(Path.of("target"), "shared-student-contract-");
      var constructor = OwnedRecords.class.getDeclaredConstructor(ApiSession.class, Path.class);
      constructor.setAccessible(true);
      var records = constructor.newInstance(api(server), directory.resolve("pending.json"));
      var student = records.reserve("Students", "parent");
      studentName.set(student.name());
      records.captured(student, 1);
      var fee = records.reserve("DeservedFees", "second-fee", "/invoiceLines/0/notes");
      feeName.set(fee.name());
      records.bindOwner(fee, student, "studentId");
      records.retainUncertainSave(fee);
      Assert.assertEquals(records.awaitRecord(fee).path("id").asInt(), 11);
    } finally {
      server.stop(0);
    }
  }

  @Test(groups = "local")
  public void capturedIdWaitsForVisibilityAndRejectsAnotherOwner() throws Exception {
    var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    var reads = new java.util.concurrent.atomic.AtomicInteger();
    var name = new java.util.concurrent.atomic.AtomicReference<String>("");
    server.createContext(
        "/Banks/42",
        exchange -> {
          boolean missing = reads.incrementAndGet() == 1;
          byte[] bytes =
              ApiSession.JSON.writeValueAsBytes(
                  java.util.Map.of("id", 42, "arabicName", name.get()));
          exchange.sendResponseHeaders(missing ? 404 : 200, bytes.length);
          exchange.getResponseBody().write(bytes);
          exchange.close();
        });
    server.start();
    try {
      Path directory = Files.createTempDirectory(Path.of("target"), "visibility-contract-");
      var constructor = OwnedRecords.class.getDeclaredConstructor(ApiSession.class, Path.class);
      constructor.setAccessible(true);
      Path journal = directory.resolve("pending.json");
      var records = constructor.newInstance(api(server), journal);
      var record = records.reserve("Banks", "delayed");
      name.set(record.name());
      records.captured(record, 42);
      Assert.assertEquals(reads.get(), 2);
      Assert.assertTrue(
          ApiSession.JSON
              .readTree(journal.toFile())
              .path("records")
              .get(0)
              .path("verified")
              .asBoolean());
      records.retainUnresolvedWrites(record);
      int readsBeforeCleanup = reads.get();
      Assert.expectThrows(AssertionError.class, records::close);
      Assert.assertEquals(
          reads.get(), readsBeforeCleanup, "Unresolved writes must block even a readable saved ID");
      Assert.assertTrue(Files.exists(journal));
      Assert.assertTrue(
          ApiSession.JSON
              .readTree(journal.toFile())
              .path("records")
              .get(0)
              .path("unresolvedWrites")
              .asBoolean());
      var other = records.reserve("Banks", "different-owner");
      Assert.expectThrows(IllegalStateException.class, () -> records.captured(other, 42));
      Assert.assertFalse(
          ApiSession.JSON
              .readTree(journal.toFile())
              .path("records")
              .get(1)
              .path("verified")
              .asBoolean());
    } finally {
      server.stop(0);
    }
  }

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
      var api = api(server);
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
      uncertain.reconcileForRecovery(java.util.Set.of("EDUPRO_AUTO_000000000000"));
      Assert.assertEquals(uncertain.remainingCount(), 1, "Another reviewed marker is not evidence");
      uncertain.reconcileForRecovery(java.util.Set.of(record.marker()));
      Assert.assertEquals(uncertain.remainingCount(), 0);
      uncertain.close();
      Assert.assertFalse(Files.exists(uncertainPath));

      var ambiguous = constructor.newInstance(api, directory.resolve("ambiguous.json"));
      var unresolved = ambiguous.reserve("Banks", "pending-writes");
      ambiguous.retainUnresolvedWrites(unresolved);
      ambiguous.reconcileForRecovery(java.util.Set.of(unresolved.marker()));
      Assert.assertEquals(
          ambiguous.remainingCount(), 1, "Pending/multiple writes cannot be waived");
    } finally {
      server.stop(0);
    }
  }

  private ApiSession api(HttpServer server) {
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
    return new ApiSession(driver, settings, context);
  }
}
