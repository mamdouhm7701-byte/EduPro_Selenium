package TestSupport;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Opt-in retries for explicitly audited read-only tests, never CRUD or business assertions. */
public final class BoundedRetryAnalyzer implements IRetryAnalyzer {
  private final ConcurrentHashMap<String, AtomicInteger> attempts = new ConcurrentHashMap<>();

  @Override
  public boolean retry(ITestResult result) {
    int limit = Integer.parseInt(System.getProperty("edupro.retryCount", "0"));
    if (limit < 0 || limit > 2)
      throw new IllegalArgumentException("edupro.retryCount must be 0..2");
    boolean readOnly = Arrays.asList(result.getMethod().getGroups()).contains("retry-safe");
    Throwable failure = result.getThrowable();
    boolean transientFailure =
        failure instanceof TimeoutException || failure instanceof StaleElementReferenceException;
    if (!readOnly || !transientFailure || limit == 0) return false;
    String key = System.identityHashCode(result.getInstance()) + ":" + AttemptMetrics.key(result);
    boolean retry =
        attempts.computeIfAbsent(key, ignored -> new AtomicInteger()).getAndIncrement() < limit;
    result.setAttribute("edupro.retryScheduled", retry);
    return retry;
  }
}
