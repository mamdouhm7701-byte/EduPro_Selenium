package TestSupport;

import com.fasterxml.jackson.core.type.TypeReference;
import java.util.Map;

public final class CaseDescriptions {
  private static final Map<String, CaseNarrative> ENTRIES = load();

  private CaseDescriptions() {}

  public static Map<String, CaseNarrative> entries() {
    return ENTRIES;
  }

  public static CaseNarrative require(String key) {
    CaseNarrative value = ENTRIES.get(key);
    if (value == null) throw new IllegalStateException("Missing case description: " + key);
    return value;
  }

  private static Map<String, CaseNarrative> load() {
    try (var input = CaseDescriptions.class.getResourceAsStream("/case-descriptions.json")) {
      if (input == null) throw new IllegalStateException("Missing case-descriptions.json");
      return Map.copyOf(
          ApiSession.JSON.readValue(input, new TypeReference<Map<String, CaseNarrative>>() {}));
    } catch (java.io.IOException failure) {
      throw new IllegalStateException("Cannot read case descriptions", failure);
    }
  }
}
