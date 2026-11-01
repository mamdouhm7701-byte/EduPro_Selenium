package TestSupport;

import java.nio.file.*;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ResultsIsolationTest {
  @Test(groups = "local")
  public void previousResultsAreArchivedWithoutTouchingRecoveryEvidence() throws Exception {
    Path target = Files.createTempDirectory(Path.of("target"), "isolation-contract-");
    Path results = Files.createDirectories(target.resolve("allure-results"));
    Files.writeString(results.resolve("old-result.json"), "old-result");
    Files.writeString(target.resolve("attempt-metrics.json"), "old-metrics");
    Path journals = Files.createDirectories(target.resolve("fixture-journals"));
    Files.writeString(journals.resolve("pending.json"), "recovery");
    DefaultResultsIsolation.archivePrevious(target);
    Assert.assertFalse(Files.exists(results));
    try (var children = Files.list(target.resolve("runs"))) {
      Path archive = children.findFirst().orElseThrow();
      Assert.assertEquals(
          Files.readString(archive.resolve("allure-results/old-result.json")), "old-result");
      Assert.assertEquals(Files.readString(archive.resolve("attempt-metrics.json")), "old-metrics");
    }
    Assert.assertEquals(Files.readString(journals.resolve("pending.json")), "recovery");
    DefaultResultsIsolation.archivePrevious(target);
  }
}
