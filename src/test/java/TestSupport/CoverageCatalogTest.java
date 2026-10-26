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
              Set.of(
                      "GeneralCodes",
                      "SchoolData",
                      "HumanResources",
                      "Items",
                      "EmployeeMovements",
                      "Invoices",
                      "FinancialMovements")
                  .contains(module));
          Assert.assertFalse(kind.equals("Warehouse") || kind.equals("TemporaryVoucher"));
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
    Assert.assertEquals(
        checked.size(),
        42,
        "The expanded scope currently contains31master screens and11document screens");
  }
}
