package TestSupport;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;
import org.testng.IExecutionListener;

/** Direct Maven runs replace the current report while preserving the previous evidence. */
public final class DefaultResultsIsolation implements IExecutionListener {
  @Override
  public void onExecutionStart() {
    Path target = Path.of("target").toAbsolutePath().normalize();
    Path selected =
        Path.of(System.getProperty("allure.results.directory", "target/allure-results"))
            .toAbsolutePath()
            .normalize();
    if (selected.equals(target.resolve("allure-results"))) archivePrevious(target);
  }

  static void archivePrevious(Path target) {
    Path results = target.resolve("allure-results");
    if (!Files.exists(results)) return;
    try {
      Path archive = target.resolve("runs").resolve("previous-maven-" + UUID.randomUUID());
      Files.createDirectories(archive);
      Files.move(results, archive.resolve("allure-results"));
      Path metrics = target.resolve("attempt-metrics.json");
      if (Files.exists(metrics)) Files.move(metrics, archive.resolve("attempt-metrics.json"));
    } catch (IOException failure) {
      throw new IllegalStateException("Cannot isolate previous Maven results", failure);
    }
  }
}
