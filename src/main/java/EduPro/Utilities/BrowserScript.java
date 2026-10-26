package EduPro.Utilities;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/** Loads versioned browser scripts from the classpath; never from the working directory. */
public final class BrowserScript {
  private static final ConcurrentHashMap<String, String> CACHE = new ConcurrentHashMap<>();

  private BrowserScript() {}

  public static Object execute(WebDriver driver, String resource, Object... arguments) {
    return ((JavascriptExecutor) driver).executeScript(source(resource), arguments);
  }

  public static String source(String resource) {
    return CACHE.computeIfAbsent(resource, BrowserScript::load);
  }

  private static String load(String resource) {
    try (var stream = BrowserScript.class.getResourceAsStream("/scripts/" + resource)) {
      if (stream == null) throw new IllegalArgumentException("Missing browser script: " + resource);
      return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException failure) {
      throw new IllegalStateException("Cannot load browser script: " + resource, failure);
    }
  }
}
