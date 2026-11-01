import EduPro.Bots.ElementActions;
import EduPro.Drivers.WebDriverFactory;
import EduPro.System_Modules.Invoices.DeservedFeeFiltersPage;
import EduPro.System_Modules.Login.*;
import EduPro.Utilities.Settings;
import TestSupport.ApiSession;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Read-only live audit. Run with the project's compiled Java 21 test classpath. */
public class BranchContextAudit {
  private static final String FILTER = "QA_CONTEXT_ABSENCE";
  private final Settings settings = Settings.load();
  private final WebDriver driver = WebDriverFactory.create(settings);
  private final SessionContextPage selection = new SessionContextPage(driver, settings);
  private final DeservedFeeFiltersPage fees = new DeservedFeeFiltersPage(driver, settings);
  private final List<Map<String, Object>> evidence = new ArrayList<>();
  private final Path output = Path.of("target/branch-context-results.json");

  private static String loadScript(String name) {
    try {
      return Files.readString(Path.of("scripts", "context", name));
    } catch (java.io.IOException error) {
      throw new IllegalStateException("Cannot read context audit script " + name, error);
    }
  }

  private Object js(String expression, Object... arguments) {
    return ((JavascriptExecutor) driver).executeScript(expression, arguments);
  }

  private void waitFor(String expression, Object... arguments) {
    new WebDriverWait(driver, Duration.ofSeconds(45))
        .until(d -> Boolean.TRUE.equals(js(expression, arguments)));
  }

  private Map<?, ?> snapshot() {
    return (Map<?, ?>) js(loadScript("fee-state.js"));
  }

  private void openFees() {
    fees.open();
    waitFor(
        "return !!document.querySelector('table tbody') &&"
            + " !document.querySelector('table[aria-busy=true]')");
  }

  private void filter() {
    openFees();
    fees.filters.show();
    fees.filters.text("studentName", FILTER);
    fees.awaitExactCodes(Set.of());
  }

  private Set<String> expectedCodes(String branch, String year) {
    var state =
        (List<?>)
            js(
                "const y=JSON.parse(localStorage.getItem('@CURRENT_YEAR')); return"
                    + " [localStorage.getItem('@BRANCH_ID'),String(y.year),y.startDate.slice(0,10),y.endDate.slice(0,10)]");
    if (!year.equals(state.get(1))) throw new IllegalStateException("Unexpected year in browser");
    var start = java.time.LocalDate.parse(state.get(2).toString());
    var end = java.time.LocalDate.parse(state.get(3).toString());
    var work =
        new EduPro.Models.WorkContext(
            branch, Integer.parseInt(state.get(0).toString()), year, year, start, end);
    var api = new ApiSession(driver, settings, work);
    var expected = new LinkedHashSet<String>();
    for (var row :
        api.list("DeservedFees?pageNumber=1&pageSize=25&fromDate=" + start + "&toDate=" + end)) {
      String code = row.path("code").asText();
      if (code.isBlank() || !expected.add(code))
        throw new IllegalStateException("Cannot establish unique expected fee codes");
    }
    return expected;
  }

  private boolean compareWithApi(Set<String> expected) {
    try {
      fees.awaitExactCodes(expected);
      return true;
    } catch (TimeoutException mismatch) {
      return false;
    }
  }

  private void switchBranch(String branch) {
    var oldRoot = driver.findElement(By.tagName("html"));
    var actions = new ElementActions(driver, settings);
    By toggle =
        By.xpath(
            "//nav//li[contains(@class,'dropdown-language')][.//*[contains(@class,'dropdown-item')"
                + " and normalize-space()="
                + ElementActions.xpathLiteral(branch)
                + "]]//a[contains(@class,'dropdown-toggle')]");
    actions.click(toggle);
    actions.click(
        By.xpath(
            "//nav//*[contains(@class,'dropdown-item') and normalize-space()="
                + ElementActions.xpathLiteral(branch)
                + "]"));
    new WebDriverWait(driver, Duration.ofSeconds(50))
        .until(org.openqa.selenium.support.ui.ExpectedConditions.stalenessOf(oldRoot));
    waitFor(
        "return [...document.querySelectorAll('nav"
            + " a.dropdown-toggle')].some(e=>e.textContent.trim()===arguments[0])",
        branch);
  }

  private void verify(String branch, String year, String operation) throws Exception {
    var item = new LinkedHashMap<String, Object>();
    evidence.add(item);
    item.put("operation", operation);
    item.put("branch", branch);
    item.put("expectedYear", year);
    try {
      boolean stays = driver.getCurrentUrl().toLowerCase(Locale.ROOT).contains("deservedfees");
      item.put("remainedOnFeeScreen", stays);
      if (!stays) openFees();
      new ElementActions(driver, settings).waits.settled();
      waitFor("return !!document.querySelector('table tbody')");
      var expected = expectedCodes(branch, year);
      item.put("expectedRowsFromScopedApi", expected.size());
      item.put("transitionMatchesApi", compareWithApi(expected));
      var transition = snapshot();
      openFees();
      item.put("freshMatchesApi", compareWithApi(expected));
      var fresh = snapshot();
      for (var key :
          List.of(
              "branch",
              "storeBranchName",
              "id",
              "storedId",
              "year",
              "menu",
              "admin",
              "permissionsMatch",
              "permissionCount",
              "actionsVisible",
              "feeBalanceEnabled",
              "filter")) item.put(key, transition.get(key));
      item.put("visibleRows", ((List<?>) transition.get("rows")).size());
      item.put("matchesFreshRows", transition.get("rows").equals(fresh.get("rows")));
      item.put(
          "matchesFreshActions",
          transition.get("actionsVisible").equals(fresh.get("actionsVisible")));
      item.put(
          "pass",
          branch.equals(transition.get("branch"))
              && year.equals(transition.get("year"))
              && transition.get("id").equals(transition.get("storedId"))
              && Boolean.TRUE.equals(transition.get("permissionsMatch"))
              && Boolean.TRUE.equals(transition.get("menu"))
              && "".equals(transition.get("filter"))
              && branch.equals(String.valueOf(transition.get("storeBranchName")).trim())
              && Boolean.TRUE.equals(item.get("transitionMatchesApi"))
              && Boolean.TRUE.equals(item.get("freshMatchesApi"))
              && Boolean.TRUE.equals(item.get("matchesFreshRows"))
              && Boolean.TRUE.equals(item.get("matchesFreshActions")));
    } finally {
      save();
    }
  }

  private void save() throws Exception {
    ApiSession.JSON.writerWithDefaultPrettyPrinter().writeValue(output.toFile(), evidence);
  }

  private Map<?, ?> listState() {
    return (Map<?, ?>) js(loadScript("list-state.js"), FILTER);
  }

  private Map<?, ?> stableList() {
    var last = new java.util.concurrent.atomic.AtomicReference<Map<?, ?>>();
    var since = new java.util.concurrent.atomic.AtomicLong();
    return new WebDriverWait(driver, Duration.ofSeconds(30))
        .ignoring(JavascriptException.class)
        .until(
            d -> {
              var current = listState();
              if (!current.equals(last.getAndSet(current))) since.set(System.nanoTime());
              if (String.valueOf(current.get("columns")).isBlank()) return null;
              return System.nanoTime() - since.get() >= Duration.ofSeconds(2).toNanos()
                  ? current
                  : null;
            });
  }

  private Set<String> authorizedLists() throws Exception {
    var paths = new TreeSet<String>();
    paths.add("salary/");
    var constructor =
        java.util.regex.Pattern.compile("super\\(\\s*driver,\\s*settings,\\s*\"([^\"]+)\"");
    for (String catalog : List.of("expanded-master-cases.json", "expanded-document-cases.json")) {
      var pages = new TreeSet<Path>();
      for (var test : ApiSession.JSON.readTree(Path.of("src/test/resources", catalog).toFile()))
        pages.add(
            Path.of(
                "src/main/java/EduPro/System_Modules",
                test.path("module").asText(),
                test.path("kind").asText() + "Page.java"));
      for (var page : pages) {
        var match = constructor.matcher(Files.readString(page));
        if (!match.find())
          throw new IllegalArgumentException("Cannot identify list route in " + page);
        paths.add(match.group(1));
      }
    }
    return paths;
  }

  private void screenMatrix(Set<String> selected) throws Exception {
    new LoginPage(driver, settings).login(settings.username(), settings.password());
    selection.prepare(settings.branch());
    var alternatives =
        selection.availableBranches().stream()
            .filter(b -> !b.equals(settings.branch()))
            .limit(2)
            .toList();
    if (alternatives.size() != 2)
      throw new IllegalStateException("Two other authorized branches required");
    var routes = authorizedLists();
    if (!routes.containsAll(selected))
      throw new IllegalArgumentException("Route outside authorized lists");
    Path resultsFile =
        Path.of(
            selected.isEmpty()
                ? "target/screen-context-results.json"
                : "target/screen-context-recheck.json");
    var records = new ArrayList<Map<String, Object>>();
    int index = 0;
    for (var path : routes) {
      String destination = alternatives.get(index++ % 2);
      if (!selected.isEmpty() && !selected.contains(path)) continue;
      var entry = new LinkedHashMap<String, Object>();
      records.add(entry);
      entry.put("route", path);
      entry.put("destination", destination);
      try {
        var list = new EduPro.System_Modules.FilteredListPage(driver, settings, path);
        selection.prepare(destination);
        list.open();
        var fresh = stableList();
        selection.prepare(alternatives.get(index % 2));
        list.open();
        var actions = new ElementActions(driver, settings);
        var panel = By.cssSelector("button.btn-filter");
        if (actions.waits.visible(panel)) list.filters.show();
        By field =
            By.cssSelector(
                "input[placeholder*='بحث'],input[placeholder*='Search'],.filter-section"
                    + " input:is(#studentName,#employeeName,#arabicName,#notes,#supplierName)");
        boolean searchable = actions.waits.visible(field);
        entry.put("filterApplied", searchable);
        if (searchable) {
          actions.type(field, FILTER);
          actions.waits.visibleElement(field).sendKeys(Keys.ENTER);
          waitFor(
              "return [...document.querySelectorAll('input')].some(e=>e.value===arguments[0])",
              FILTER);
        }
        switchBranch(destination);
        actions.waits.visibleElement(By.cssSelector("table thead"));
        actions.waits.settled();
        Map<?, ?> transition;
        try {
          transition =
              new WebDriverWait(driver, settings.timeout())
                  .ignoring(JavascriptException.class)
                  .until(
                      d -> {
                        var actual = listState();
                        return fresh.equals(actual) ? actual : null;
                      });
        } catch (TimeoutException mismatch) {
          transition = stableList();
        }
        entry.put("year", transition.get("year"));
        entry.put("filterClear", transition.get("filterClear"));
        entry.put("matchedRows", transition.get("rows").equals(fresh.get("rows")));
        entry.put("transitionRows", ((List<?>) transition.get("rows")).size());
        if (!Boolean.TRUE.equals(entry.get("matchedRows"))) {
          list.open();
          var reopened = stableList();
          entry.put(
              "transitionMatchesReopened", transition.get("rows").equals(reopened.get("rows")));
          entry.put("baselineMatchesReopened", fresh.get("rows").equals(reopened.get("rows")));
        }
        entry.put("rowCount", ((List<?>) fresh.get("rows")).size());
        entry.put("matchedActions", transition.get("actions").equals(fresh.get("actions")));
        entry.put("actions", fresh.get("actions"));
        entry.put(
            "pass",
            transition.equals(fresh)
                && destination.equals(transition.get("branch"))
                && transition.get("id").equals(transition.get("stored"))
                && Boolean.TRUE.equals(transition.get("filterClear"))
                && EduPro.Utilities.FiscalPeriods.latest(selection.availableYears())
                    .equals(transition.get("year")));
      } catch (RuntimeException error) {
        entry.put("error", error.getClass().getSimpleName());
        entry.put("pass", false);
        entry.put(
            "step",
            Arrays.stream(error.getStackTrace())
                .filter(frame -> frame.getClassName().equals("BranchContextAudit"))
                .findFirst()
                .map(Object::toString)
                .orElse("setup"));
      }
      ApiSession.JSON.writerWithDefaultPrettyPrinter().writeValue(resultsFile.toFile(), records);
    }
    selection.prepare(settings.branch());
  }

  private void run() throws Exception {
    new LoginPage(driver, settings).login(settings.username(), settings.password());
    selection.prepare(settings.branch());
    var branches = new ArrayList<>(selection.availableBranches());
    branches.remove(settings.branch());
    branches.add(settings.branch());
    for (String branch : branches) {
      try {
        filter();
        switchBranch(branch);
        String latest = EduPro.Utilities.FiscalPeriods.latest(selection.availableYears());
        verify(branch, latest, "branch switch");
        String older =
            selection.availableYears().stream()
                .filter(y -> !y.equals(latest))
                .reduce((a, b) -> b)
                .orElse(null);
        if (older != null) {
          filter();
          selection.selectYear(older);
          verify(branch, older, "previous year");
          filter();
          selection.selectYear(latest);
          verify(branch, latest, "restore latest year");
        }
      } catch (RuntimeException e) {
        evidence.add(
            Map.of(
                "branch",
                branch,
                "error",
                e.getClass().getSimpleName(),
                "location",
                Arrays.stream(e.getStackTrace())
                    .filter(frame -> frame.getClassName().equals("BranchContextAudit"))
                    .findFirst()
                    .map(Object::toString)
                    .orElse("setup")));
        save();
      }
    }
    selection.prepare(settings.branch());
  }

  public static void main(String[] args) throws Exception {
    var audit = new BranchContextAudit();
    try {
      if (args.length > 0 && args[0].equals("--lists"))
        audit.screenMatrix(Set.copyOf(Arrays.asList(args).subList(1, args.length)));
      else if (args.length == 0) audit.run();
      else throw new IllegalArgumentException("Expected --lists or no arguments");
    } finally {
      audit.driver.quit();
    }
  }
}
