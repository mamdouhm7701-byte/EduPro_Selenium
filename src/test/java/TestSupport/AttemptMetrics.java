package TestSupport;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.testng.*;
import org.testng.xml.XmlSuite;

/** One invocation's first-attempt KPI and retries; never merges independent runs. */
public final class AttemptMetrics implements IReporter, IInvokedMethodListener {
  private final java.util.concurrent.atomic.AtomicLong sequence =
      new java.util.concurrent.atomic.AtomicLong();

  @Override
  public void beforeInvocation(IInvokedMethod invocation, ITestResult result) {
    if (invocation.isTestMethod())
      result.setAttribute("edupro.attemptSequence", sequence.incrementAndGet());
  }

  private static long attemptOrder(ITestResult result) {
    Object value = result.getAttribute("edupro.attemptSequence");
    return value instanceof Number number ? number.longValue() : result.getStartMillis();
  }

  static String key(ITestResult result) {
    return result.getTestClass().getName()
        + "."
        + result.getMethod().getMethodName()
        + Arrays.deepToString(result.getParameters());
  }

  @Override
  public void generateReport(
      List<XmlSuite> xmlSuites, List<ISuite> suites, String outputDirectory) {
    Map<String, List<ITestResult>> cases = new TreeMap<>();
    int configurationFailures = 0;
    for (ISuite suite : suites)
      for (ISuiteResult suiteResult : suite.getResults().values()) {
        ITestContext context = suiteResult.getTestContext();
        configurationFailures += context.getFailedConfigurations().size();
        for (IResultMap map :
            List.of(
                context.getPassedTests(), context.getFailedTests(), context.getSkippedTests())) {
          for (ITestResult result : map.getAllResults()) {
            String scopedKey = suite.getName() + "/" + context.getName() + "/" + key(result);
            cases.computeIfAbsent(scopedKey, ignored -> new ArrayList<>()).add(result);
          }
        }
      }
    int firstPassed = 0, flaky = 0, retries = 0;
    List<Map<String, Object>> details = new ArrayList<>();
    for (var entry : cases.entrySet()) {
      var results = entry.getValue();
      results.sort(Comparator.comparingLong(AttemptMetrics::attemptOrder));
      boolean firstSuccess = results.getFirst().isSuccess();
      boolean recovered =
          !firstSuccess && results.stream().skip(1).anyMatch(ITestResult::isSuccess);
      if (firstSuccess) firstPassed++;
      if (recovered) flaky++;
      retries += results.size() - 1;
      details.add(
          Map.of(
              "case",
              entry.getKey(),
              "firstPassed",
              firstSuccess,
              "flaky",
              recovered,
              "attempts",
              results.stream()
                  .map(
                      result ->
                          Map.of(
                              "start",
                              result.getStartMillis(),
                              "status",
                              result.isSuccess()
                                  ? "passed"
                                  : result.getThrowable() instanceof SkipException
                                      ? "skipped"
                                      : result.getStatus() == ITestResult.SKIP
                                              && !result.wasRetried()
                                          ? "skipped"
                                          : "failed",
                              "retried",
                              result.wasRetried()))
                  .toList()));
    }
    var report = new LinkedHashMap<String, Object>();
    report.put("scope", "single TestNG invocation; first attempts include skipped/blocked cases");
    report.put("cases", cases.size());
    report.put("firstAttemptPassed", firstPassed);
    report.put("firstAttemptPassRate", cases.isEmpty() ? 0 : 100.0 * firstPassed / cases.size());
    report.put("flakyRecovered", flaky);
    report.put("retryAttempts", retries);
    report.put("configurationFailures", configurationFailures);
    report.put("details", details);
    Path output =
        Path.of(System.getProperty("allure.results.directory", "target/allure-results"))
            .toAbsolutePath()
            .getParent()
            .resolve("attempt-metrics.json");
    try {
      Files.createDirectories(output.getParent());
      ApiSession.JSON.writerWithDefaultPrettyPrinter().writeValue(output.toFile(), report);
    } catch (java.io.IOException failure) {
      throw new IllegalStateException("Cannot write first-attempt metrics", failure);
    }
  }
}
