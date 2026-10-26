package TestSupport;

import EduPro.System_Modules.DocumentPage;
import EduPro.System_Modules.MasterPage;
import java.util.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Detect a broken catalog before opening browsers or preparing server records. */
public class CoverageCatalogTest {
  @Test(groups = "local")
  public void coveragePointsToAuthorizedPublicPageConstructors() throws Exception {
    var ids = new HashSet<String>();
    var checked = new HashSet<String>();
    for (String resource :
        List.of(
            "expanded-master-cases.json",
            "expanded-document-cases.json",
            "advanced-master-filters.json",
            "document-filter-cases.json")) {
      try (var input = getClass().getClassLoader().getResourceAsStream(resource)) {
        Assert.assertNotNull(input, resource);
        for (var c : ApiSession.JSON.readTree(input)) {
          Assert.assertTrue(ids.add(c.path("id").asText()), "Duplicate case id " + c.path("id"));
          String module = c.path("module").asText(), kind = c.path("kind").asText();
          Assert.assertTrue(
              RecoveryScopes.allowed(c.path("endpoint").asText()),
              "Unknown endpoint in coverage catalog: " + c.path("endpoint"));
          Assert.assertTrue(
              AuthorizedScope.classes().contains("EduPro.Tests." + module + "." + kind + "Test"),
              "Screen lacks authorized base tests: " + module + "." + kind);
          String name = "EduPro.System_Modules." + module + "." + kind + "Page";
          if (checked.add(name)) {
            Class<?> page = Class.forName(name);
            Assert.assertTrue(
                (resource.contains("master") ? MasterPage.class : DocumentPage.class)
                    .isAssignableFrom(page),
                name);
            page.getConstructor(
                org.openqa.selenium.WebDriver.class, EduPro.Utilities.Settings.class);
          }
        }
      }
    }
    Assert.assertFalse(checked.isEmpty(), "Coverage catalog must not be empty");
  }

  @Test(groups = "local")
  public void descriptionsResolveToExistingTestsAndCoverAuthorizedMethods() throws Exception {
    for (String key : CaseDescriptions.entries().keySet()) {
      int separator = key.lastIndexOf('.');
      Class<?> type = Class.forName(key.substring(0, separator));
      String method = key.substring(separator + 1);
      Assert.assertTrue(
          Arrays.stream(type.getMethods())
              .anyMatch(
                  m ->
                      m.getName().equals(method)
                          && m.isAnnotationPresent(org.testng.annotations.Test.class)),
          "Stale description: " + key);
    }
    for (String name : AuthorizedScope.classes()) {
      for (var method : Class.forName(name).getMethods()) {
        var test = method.getAnnotation(org.testng.annotations.Test.class);
        if (test == null || !Arrays.asList(test.groups()).contains("ui")) continue;
        if (Arrays.stream(method.getParameterTypes())
            .anyMatch(DocumentedCase.class::isAssignableFrom)) continue;
        if (!RuntimeCaseDocumentation.class.isAssignableFrom(Class.forName(name)))
          CaseDescriptions.require(name + "." + method.getName());
      }
    }
  }
}
