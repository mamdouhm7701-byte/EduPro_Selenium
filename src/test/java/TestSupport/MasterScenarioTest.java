package TestSupport;

import EduPro.Models.MasterData;
import EduPro.System_Modules.MasterPage;
import org.testng.Assert;
import org.testng.annotations.*;

public abstract class MasterScenarioTest extends BaseTest {
  protected ApiSession api;
  protected OwnedRecords fixtures;

  @BeforeMethod(alwaysRun = true)
  public void beginScenario() {
    if (driver == null || context == null)
      throw new IllegalStateException("No verified UI session");
    api = new ApiSession(driver, settings, context);
    fixtures = new OwnedRecords(api);
  }

  @AfterMethod(alwaysRun = true)
  public void cleanupScenario() {
    if (fixtures != null) {
      fixtures.close();
      fixtures = null;
    }
  }

  protected void cancelAddAndVerify(MasterPage page, String kind, String endpoint) {
    var record = fixtures.reserve(endpoint, kind + "-cancel-add");
    var data = new MasterFixtures(fixtures, context).prepare(kind, record.name());
    page.open();
    page.beginAdd();
    var observer = new SaveObserver(driver);
    observer.watch(fixtures.saveIdentity(record));
    fixtures.retainUncertainSave(record);
    try {
      page.fill(data.ui());
      page.closeWithoutSaving();
      observer.awaitUnwritten(settings.timeout());
      Assert.assertTrue(
          fixtures.read(record).isNull(),
          "Cancelled input must be absent from the complete saved collection");
    } finally {
      // Cancellation can itself trigger a write. Only its post-action observer is evidence;
      // missing hooks after navigation must leave the journal available for recovery.
      if (observer.definitelyUnwritten()) fixtures.releaseUnwritten(record);
      else fixtures.retainUnresolvedWrites(record);
    }
    page.open();
    Assert.assertTrue(
        fixtures.read(record).isNull(),
        "Cancelled input must be absent from the complete saved collection");
    Assert.assertFalse(
        page.containsExact(record.name()), "Cancelled input must not appear in the refreshed list");
  }

  protected void preserveBilingualAndVerify(MasterPage page, String kind, String endpoint) {
    var record = fixtures.reserve(endpoint, kind + "-bilingual");
    String arabic = record.marker() + "_عربي", english = record.marker() + "_English";
    var data = new MasterFixtures(fixtures, context).prepare(kind, record.name());
    data.ui().field("arabicName", arabic).field("englishName", english);
    page.open();
    page.beginAdd();
    page.fill(data.ui());
    var observer = new SaveObserver(driver);
    observer.watch(fixtures.saveIdentity(record));
    fixtures.retainUncertainSave(record);
    try {
      page.save();
    } catch (RuntimeException failure) {
      if (observer.definitelyUnwritten()) fixtures.releaseUnwritten(record);
      else fixtures.retainUnresolvedWrites(record);
      throw failure;
    }
    fixtures.captured(record, observer.savedId(fixtures, record));
    var saved = fixtures.read(record);
    Assert.assertEquals(
        saved.path("arabicName").asText(), arabic, "Arabic characters must persist independently");
    Assert.assertEquals(
        saved.path("englishName").asText(),
        english,
        "English characters must persist independently");
    page.open();
    Assert.assertTrue(page.waitForExact(arabic), "Arabic name must survive refresh");
  }

  protected void addAndVerify(MasterPage page, String kind, String endpoint) {
    var record = fixtures.reserve(endpoint, kind + "-add");
    var data = new MasterFixtures(fixtures, context).prepare(kind, record.name());
    page.open();
    page.beginAdd();
    var observer = new SaveObserver(driver);
    observer.watch(fixtures.saveIdentity(record));
    page.fill(data.ui());
    fixtures.retainUncertainSave(record);
    try {
      page.save();
    } catch (RuntimeException failure) {
      if (observer.definitelyUnwritten()) fixtures.releaseUnwritten(record);
      else fixtures.retainUnresolvedWrites(record);
      throw failure;
    }
    fixtures.captured(record, observer.savedId(fixtures, record));
    var saved = fixtures.read(record);
    Assert.assertEquals(saved.path("arabicName").asText(), record.name());
    Assert.assertEquals(saved.path("englishName").asText(), record.name());
    page.open();
    Assert.assertTrue(page.waitForExact(record.name()), "Saved record must appear after refresh");
  }

  protected void editAndVerify(MasterPage page, String kind, String endpoint) {
    var data = new MasterFixtures(fixtures, context).prepare(kind, "fixture");
    var record = fixtures.createMaster(endpoint, kind + "-edit", data.extras());
    String changed = record.name() + "_EDIT";
    page.open();
    page.beginEdit(record.name());
    var observer = new SaveObserver(driver);
    observer.watch(fixtures.saveIdentity(record));
    page.fill(MasterData.named(changed));
    page.save();
    observer.awaitSuccessfulResponse();
    Assert.assertEquals(fixtures.read(record).path("arabicName").asText(), changed);
    Assert.assertEquals(fixtures.read(record).path("englishName").asText(), changed);
    page.open();
    Assert.assertTrue(page.waitForExact(changed), "Updated record must survive refresh");
  }

  protected void deleteAndVerify(MasterPage page, String kind, String endpoint) {
    var data = new MasterFixtures(fixtures, context).prepare(kind, "fixture");
    var record = fixtures.createMaster(endpoint, kind + "-delete", data.extras());
    page.open();
    page.deleteExact(record.name());
    fixtures.awaitDeleted(record);
    page.open();
    Assert.assertFalse(
        page.containsExact(record.name()), "Deleted record must stay absent after refresh");
  }
}
