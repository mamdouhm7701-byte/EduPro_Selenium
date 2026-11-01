package TestSupport;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Writes recovery evidence atomically, keeping the previous version if replacement fails. */
final class FixtureJournal {
  private FixtureJournal() {}

  static void write(
      Path journal, Map<String, Object> context, List<? extends Map<String, Object>> entries) {
    try {
      Files.createDirectories(journal.getParent());
      Path temporary = journal.resolveSibling(journal.getFileName() + ".tmp");
      ApiSession.JSON
          .writerWithDefaultPrettyPrinter()
          .writeValue(
              temporary.toFile(),
              Map.of("schemaVersion", 2, "context", context, "records", entries));
      Files.move(
          temporary, journal, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    } catch (IOException failure) {
      throw new IllegalStateException("Cannot journal owned test records", failure);
    }
  }
}
