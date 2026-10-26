package EduPro.Models;

import java.util.LinkedHashMap;
import java.util.Map;

public record MasterData(Map<String, String> fields, Map<String, String> choices) {
  public static MasterData named(String name) {
    var fields = new LinkedHashMap<String, String>();
    fields.put("arabicName", name);
    fields.put("englishName", name);
    return new MasterData(fields, new LinkedHashMap<>());
  }

  public MasterData field(String key, String value) {
    fields.put(key, value);
    return this;
  }

  public MasterData choice(String key, String value) {
    choices.put(key, value);
    return this;
  }
}
