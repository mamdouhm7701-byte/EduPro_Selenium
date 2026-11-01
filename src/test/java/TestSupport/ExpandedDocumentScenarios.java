package TestSupport;

import EduPro.System_Modules.DocumentPage;
import java.lang.reflect.Method;
import java.util.*;
import org.testng.Assert;
import org.testng.annotations.*;

public abstract class ExpandedDocumentScenarios extends DocumentScenarioTest {
  protected abstract String module();

  @DataProvider(name = "documents")
  public Object[][] documents(Method method) throws Exception {
    try (var input =
        getClass().getClassLoader().getResourceAsStream("expanded-document-cases.json")) {
      if (input == null) throw new IllegalStateException("Missing document coverage catalog");
      var cases = new ArrayList<Object[]>();
      String selection = System.getProperty("edupro.caseIds", "");
      var ids = selection.isBlank() ? Set.<String>of() : Set.of(selection.split(","));
      for (var c : ApiSession.JSON.readTree(input))
        if (c.path("module").asText().equals(module())
            && c.path("operation").asText().equals(method.getName()))
          if (ids.isEmpty() || ids.contains(c.path("id").asText()))
            cases.add(new Object[] {ApiSession.JSON.treeToValue(c, DocumentCoverageCase.class)});
      if (cases.isEmpty())
        throw new IllegalStateException(
            "No document cases for " + module() + "/" + method.getName());
      return cases.toArray(Object[][]::new);
    }
  }

  private DocumentPage page(DocumentCoverageCase c) throws Exception {
    return (DocumentPage)
        Class.forName("EduPro.System_Modules." + c.module() + "." + c.kind() + "Page")
            .getConstructor(org.openqa.selenium.WebDriver.class, EduPro.Utilities.Settings.class)
            .newInstance(driver, settings);
  }

  @Test(
      groups = {"ui", "expanded", "document-cancellation"},
      dataProvider = "documents")
  public void cancelNewDocument(DocumentCoverageCase c) throws Exception {
    var p = page(c);
    var record =
        fixtures.reserve(
            c.endpoint(),
            c.kind() + "-cancel-new",
            c.kind().equals("ReturnInvoice") ? "/invoiceLines/0/notes" : "notes");
    var data = new DocumentFixtures(fixtures, context, api).prepare(c.kind(), record);
    p.openNew();
    var observer = new SaveObserver(driver);
    observer.watch(fixtures.saveIdentity(record));
    fixtures.retainUncertainSave(record);
    try {
      p.fill(data);
      p.discardChanges();
      observer.awaitUnwritten(settings.timeout());
      Assert.assertTrue(
          fixtures.read(record).isNull(),
          "Leaving the new form must not create a financial document");
    } finally {
      // A discard/navigation handler can send a write after form filling. Check the observer
      // after that action; if navigation lost its hooks, retain uncertainty for recovery.
      if (observer.definitelyUnwritten()) fixtures.releaseUnwritten(record);
      else fixtures.retainUnresolvedWrites(record);
    }
  }

  @Test(
      groups = {"ui", "expanded", "document-cancellation"},
      dataProvider = "documents")
  public void cancelDocumentEdit(DocumentCoverageCase c) throws Exception {
    var p = page(c);
    var record = create(p, c.kind(), c.endpoint(), "cancel-edit");
    var before = fixtures.read(record).deepCopy();
    p.openEdit(before.path("id").asInt(), listIdentity(c.kind(), record));
    String field = verificationField(c.kind()),
        changed = field.equals("value") ? "35" : record.name() + "_DISCARDED";
    // The route/form can render before the record GET hydrates its fields.
    p.waitForValue(field, initialValue(c.kind(), record));
    p.value(field, changed);
    p.waitForValue(field, changed);
    p.discardChanges();
    Assert.assertEquals(
        fixtures.read(record), before, "Discarded edit must preserve all saved fields and links");
  }

  @Test(
      groups = {"ui", "expanded", "document-cancellation"},
      dataProvider = "documents")
  public void cancelDocumentDelete(DocumentCoverageCase c) throws Exception {
    var p = page(c);
    var record = create(p, c.kind(), c.endpoint(), "cancel-delete");
    var before = fixtures.read(record).deepCopy();
    p.cancelDelete(
        before.path("id").asInt(), before.path("code").asText(), listIdentity(c.kind(), record));
    Assert.assertEquals(
        fixtures.read(record),
        before,
        "Canceled delete must preserve all document fields and links");
  }
}
