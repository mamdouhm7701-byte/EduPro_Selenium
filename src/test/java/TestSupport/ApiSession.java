package TestSupport;

import EduPro.Models.WorkContext;
import EduPro.Utilities.Settings;
import com.fasterxml.jackson.databind.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/** Fixture and assertion transport only. UI scenarios never delegate their tested action here. */
public final class ApiSession {
  public static final ObjectMapper JSON = new ObjectMapper();
  private static final HttpClient CLIENT =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(25)).build();
  private final Settings settings;
  private final WorkContext context;
  private final String token;
  private final WebDriver driver;

  public ApiSession(WebDriver driver, Settings settings, WorkContext context) {
    this.driver = driver;
    this.settings = settings;
    this.context = context;
    token =
        (String)
            ((JavascriptExecutor) driver)
                .executeScript("return localStorage.getItem('@ACCESS_TOKEN')");
    if (token == null
        || token.isBlank()
        || context.branchId() <= 0
        || context.fiscalYear().isBlank())
      throw new IllegalStateException("A verified authenticated work context is required");
    verifyBrowserContext();
  }

  private void verifyBrowserContext() {
    Object branch =
        ((JavascriptExecutor) driver).executeScript("return localStorage.getItem('@BRANCH_ID')");
    Object year =
        ((JavascriptExecutor) driver)
            .executeScript(
                "return JSON.parse(localStorage.getItem('@CURRENT_YEAR')||'{}').year?.toString()");
    if (!Integer.toString(context.branchId()).equals(branch) || !context.fiscalYear().equals(year))
      throw new IllegalStateException("Browser context changed; fixture writes are disabled");
  }

  public JsonNode get(String path) {
    return request("GET", path, null);
  }

  public Map<String, Object> journalContext() {
    return Map.of(
        "apiUrl",
        settings.apiUrl(),
        "branchId",
        context.branchId(),
        "fiscalYear",
        context.fiscalYear());
  }

  public JsonNode create(String path, Map<String, Object> data) {
    return request("POST", path, data);
  }

  public void delete(String path) {
    request("DELETE", path, null);
  }

  private JsonNode request(String method, String path, Object body) {
    verifyBrowserContext();
    try {
      var request =
          HttpRequest.newBuilder(URI.create(settings.apiUrl() + path))
              .timeout(Duration.ofSeconds(40))
              .header("Authorization", "Bearer " + token)
              .header("Branch", Integer.toString(context.branchId()))
              .header("FiscalYear", context.fiscalYear())
              .header("Language", "ar")
              .header("Content-Type", "application/json")
              .method(
                  method,
                  body == null
                      ? HttpRequest.BodyPublishers.noBody()
                      : HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body)))
              .build();
      var response = ReadRetry.send(CLIENT, request);
      if (response.statusCode() == 404 && (method.equals("GET") || method.equals("DELETE")))
        return JSON.nullNode();
      if (response.statusCode() < 200 || response.statusCode() >= 300)
        throw new ApiFailure(method, path, response.statusCode(), response.body());
      return response.body().isBlank() ? JSON.nullNode() : JSON.readTree(response.body());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("API operation interrupted", e);
    } catch (java.io.IOException e) {
      throw new IllegalStateException("API operation failed: " + method + " " + path, e);
    }
  }

  public List<JsonNode> list(String endpoint) {
    return records(get(endpoint), endpoint);
  }

  private List<JsonNode> records(JsonNode root, String endpoint) {
    if (root.isArray()) {
      var values = new ArrayList<JsonNode>();
      root.forEach(values::add);
      return values;
    }
    for (String key : List.of("items", "data", "results", "pageData"))
      if (root.path(key).isArray()) {
        var values = new ArrayList<JsonNode>();
        root.path(key).forEach(values::add);
        return values;
      }
    throw new IllegalStateException("Expected a record list from " + endpoint);
  }

  public boolean absentFromCompleteList(String endpoint, int id) {
    int seen = 0;
    for (int page = 1; page <= 1000; page++) {
      JsonNode root = get(endpoint + "?pageNumber=" + page + "&pageSize=200");
      var values = records(root, endpoint);
      if (values.stream().anyMatch(v -> v.path("id").asInt() == id)) return false;
      seen += values.size();
      if (root.isArray() || (root.has("totalRecords") && seen >= root.path("totalRecords").asInt()))
        return true;
      if (values.isEmpty()) break;
    }
    throw new IllegalStateException(
        "Cannot prove absence without complete pagination: " + endpoint);
  }

  public JsonNode findOwnedRecord(
      String endpoint, java.util.function.Predicate<JsonNode> ownership) {
    int seen = 0;
    JsonNode matched = null;
    for (int page = 1; page <= 1000; page++) {
      JsonNode root = get(endpoint + "?pageNumber=" + page + "&pageSize=200");
      var values = records(root, endpoint);
      for (JsonNode value : values)
        if (ownership.test(value)) {
          if (matched != null)
            throw new IllegalStateException(
                "Multiple records match the owned fixture identity: " + endpoint);
          matched = value;
        }
      seen += values.size();
      if (root.isArray()
          || (root.has("totalRecords") && seen >= root.path("totalRecords").asInt())
          || (root.has("totalCount") && seen >= root.path("totalCount").asInt()))
        return matched == null ? JSON.nullNode() : matched;
      if (values.isEmpty())
        throw new IllegalStateException("Cannot establish complete fixture lookup: " + endpoint);
    }
    throw new IllegalStateException("Fixture lookup pagination exceeded safety limit: " + endpoint);
  }
}
