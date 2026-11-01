package EduPro.Tests;

import TestSupport.*;
import TestSupport.BaseTest;
import io.qameta.allure.Allure;
import java.nio.file.Path;
import org.testng.annotations.Test;

/** Explicit opt-in recovery; never selected by normal CRUD or local suites. */
public class FixtureRecoveryTest extends BaseTest {
  @Test(
      groups = "recovery",
      description = "استرجاع وتنظيف سجلات اختبارات محددة مع إثبات الملكية والسياق")
  public void recoverExplicitJournals() {
    String requested = System.getProperty("edupro.recovery.journals", "");
    if (requested.isBlank())
      throw new IllegalArgumentException(
          "Specify edupro.recovery.journals as comma-separated journal filenames");
    var api = new ApiSession(driver, settings, context);
    String reviewed = System.getProperty("edupro.recovery.reviewedAbsentMarkers", "");
    var markers =
        reviewed.isBlank() ? java.util.Set.<String>of() : java.util.Set.of(reviewed.split(","));
    var failures = new java.util.ArrayList<Throwable>();
    for (String filename : requested.split(",")) {
      var records = OwnedRecords.loadForRecovery(api, Path.of(filename.strip()));
      Allure.addAttachment(
          "Reconciliation " + filename, String.join("\n", records.reconcileForRecovery(markers)));
      Throwable last = null;
      for (int attempt = 0; attempt < 4 && records.remainingCount() > 0; attempt++) {
        int before = records.remainingCount();
        try {
          records.close();
          last = null;
        } catch (AssertionError error) {
          last = error;
        }
        if (records.remainingCount() >= before) break;
      }
      Allure.addAttachment(
          "استرجاع " + filename, "Remaining owned records: " + records.remainingCount());
      if (records.remainingCount() > 0)
        failures.add(last == null ? new AssertionError("Unresolved journal " + filename) : last);
    }
    if (!failures.isEmpty()) {
      var failure = new AssertionError("Some owned recovery records remain; journals retained");
      failures.forEach(failure::addSuppressed);
      throw failure;
    }
  }
}
