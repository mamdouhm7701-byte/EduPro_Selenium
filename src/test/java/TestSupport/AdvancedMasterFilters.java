package TestSupport;

import EduPro.Components.FilterPanel;
import EduPro.System_Modules.MasterPage;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.*;
import org.testng.Assert;
import org.testng.annotations.*;

public abstract class AdvancedMasterFilters extends MasterScenarioTest {
  protected abstract String module();

  private record Fixture(
      OwnedRecord record,
      JsonNode saved,
      MasterFixtures.Prepared prepared,
      OwnedRecord guardian,
      String motherName) {
    String name() {
      return saved.path("arabicName").asText();
    }
  }

  @DataProvider(name = "fieldFilters")
  public Object[][] cases() throws Exception {
    try (var input =
        getClass().getClassLoader().getResourceAsStream("advanced-master-filters.json")) {
      if (input == null) throw new IllegalStateException("Missing advanced filter catalog");
      var rows = new ArrayList<Object[]>();
      String selection = System.getProperty("edupro.caseIds", "");
      var ids = selection.isBlank() ? Set.<String>of() : Set.of(selection.split(","));
      for (var node : ApiSession.JSON.readTree(input))
        if (node.path("module").asText().equals(module())
            && (ids.isEmpty() || ids.contains(node.path("id").asText())))
          rows.add(
              new Object[] {ApiSession.JSON.treeToValue(node, AdvancedMasterFilterCase.class)});
      if (rows.isEmpty()) throw new IllegalStateException("No advanced filters for " + module());
      return rows.toArray(Object[][]::new);
    }
  }

  private Fixture prepare(AdvancedMasterFilterCase c, Fixture first, boolean second) {
    var data = new MasterFixtures(fixtures, context).prepare(c.kind(), "filter-data");
    var extras = data.extras();
    OwnedRecord guardian = null;
    String motherName = null;
    if (c.kind().equals("Student")
        && (c.field().startsWith("guardian") || c.field().equals("motherName"))) {
      motherName = "QA_MOTHER_" + UUID.randomUUID().toString().substring(0, 12);
      guardian =
          fixtures.createMaster(
              "Guardians",
              "filter-parent",
              Map.of(
                  "nationalityId",
                  extras.get("nationalityId"),
                  "fatherIdentityNo",
                  "9"
                      + Long.toString(Math.abs(UUID.randomUUID().getLeastSignificantBits()))
                          .substring(0, 9),
                  "motherName",
                  motherName));
      extras.put("guardianId", fixtures.read(guardian).path("id").asInt());
      data.ui().choice("guardians", guardian.name());
      if (c.field().equals("motherName")) {
        var detail = api.get("Guardians/" + fixtures.read(guardian).path("id").asInt());
        io.qameta.allure.Allure.addAttachment(
            "تفاصيل ولي الأمر المملوك وإثبات اسم الأم", detail.toPrettyString());
        Assert.assertEquals(
            detail.path("motherName").asText(),
            motherName,
            "Mother-name filter requires a persisted parent detail value");
      }
    }
    if (c.kind().equals("Employee"))
      extras.put(
          "mobileNumber",
          "05"
              + Long.toString(Math.abs(UUID.randomUUID().getLeastSignificantBits()))
                  .substring(0, 8));
    if (c.field().equals("gender") && second) extras.put("gender", "female");
    if (c.kind().equals("Student") && second && Set.of("row", "class").contains(c.field())) {
      int stage = ((Number) first.prepared.extras().get("stageId")).intValue(), row;
      if (c.field().equals("class")) row = ((Number) first.prepared.extras().get("row")).intValue();
      else
        row =
            fixtures
                .read(fixtures.createMaster("Rows", "filter-row", Map.of("stageId", stage)))
                .path("id")
                .asInt();
      var classroom =
          fixtures.createMaster(
              "Classrooms",
              "filter-class",
              Map.of("stageId", stage, "row", row, "studentsCount", 20));
      extras.put("stageId", stage);
      extras.put("row", row);
      extras.put("classroomId", fixtures.read(classroom).path("id").asInt());
    }
    var record =
        fixtures.createMasterWithIndependentNames(
            c.endpoint(), second ? "filter-b" : "filter-a", extras);
    var saved = fixtures.read(record);
    return new Fixture(record, saved, data, guardian, motherName);
  }

  private String query(AdvancedMasterFilterCase c, Fixture data) {
    String field = c.field();
    return switch (field) {
      case "studentCode", "employeeCode" -> data.saved.path("code").asText();
      case "studentName", "employeeName", "arabicName" -> data.name();
      case "englishName", "identityNumber", "mobileNumber" -> data.saved.path(field).asText();
      case "barcode" -> data.saved.path("mainUnitBarcode").asText();
      case "guardianCode" -> fixtures.read(data.guardian).path("code").asText();
      case "guardianIdentityNumber" ->
          fixtures.read(data.guardian).path("fatherIdentityNo").asText();
      case "motherName" -> data.motherName;
      case "guardianName" -> data.guardian.name();
      case "class" -> data.prepared.ui().choices().get("classRoom");
      default -> data.prepared.ui().choices().get(field);
    };
  }

  private boolean choice(String field) {
    return Set.of(
            "nationality",
            "gender",
            "stage",
            "row",
            "class",
            "department",
            "division",
            "job",
            "category",
            "store")
        .contains(field);
  }

  @Test(
      groups = {"ui", "expanded", "filters"},
      dataProvider = "fieldFilters")
  public void singleAndCombinedFilters(AdvancedMasterFilterCase c) throws Exception {
    var initial = prepare(c, null, false);
    var second = prepare(c, initial, true);
    var a =
        new Fixture(
            initial.record,
            fixtures.read(initial.record),
            initial.prepared,
            initial.guardian,
            initial.motherName);
    var b =
        new Fixture(
            second.record,
            fixtures.read(second.record),
            second.prepared,
            second.guardian,
            second.motherName);
    var page =
        (MasterPage)
            Class.forName("EduPro.System_Modules." + c.module() + "." + c.kind() + "Page")
                .getConstructor(
                    org.openqa.selenium.WebDriver.class, EduPro.Utilities.Settings.class)
                .newInstance(driver, settings);
    page.open();
    page.awaitNamesVisible(Set.of(a.name(), b.name()));
    var panel = new FilterPanel(driver, settings);
    panel.show();
    var reads = new FilterReadObserver(driver, c.endpoint());
    try {
      if (c.field().equals("conflict")) {
        String name =
            c.kind().equals("Student")
                ? "studentName"
                : c.kind().equals("Employee") ? "employeeName" : "arabicName";
        String foreign =
            c.kind().equals("Student")
                ? "nationality"
                : c.kind().equals("Employee") ? "department" : "category";
        panel.text(name, a.name());
        page.awaitNameVisibility(a.name(), b.name());
        panel.choice(foreign, b.prepared.ui().choices().get(foreign));
        try {
          page.awaitNoResults();
        } catch (org.openqa.selenium.TimeoutException mismatch) {
          throw new AssertionError(
              "بقيت نتائج بعد دمج شرطين متعارضين: اسم A وقيمة تخص B. المتوقع عدم وجود نتائج. راجع الصورة وطلبات الفلتر وترتيب وصول الاستجابات لتحديد سبب النتيجة القديمة.",
              mismatch);
        }
        Assert.assertEquals(
            page.filteredRecordCount(), 0L, "Conflicting filters must not expose unrelated rows");
      } else if (c.field().equals("reset")) {
        String name =
            c.kind().equals("Student")
                ? "studentName"
                : c.kind().equals("Employee") ? "employeeName" : "arabicName";
        panel.text(name, a.name());
        page.awaitNameVisibility(a.name(), b.name());
        panel.text(name, "");
        new org.openqa.selenium.support.ui.WebDriverWait(driver, settings.timeout())
            .until(d -> page.containsExact(a.name()) && page.containsExact(b.name()));
        Assert.assertTrue(page.containsExact(a.name()));
        Assert.assertTrue(page.containsExact(b.name()));
      } else {
        String value = query(c, a);
        Assert.assertTrue(
            value != null && !value.isBlank(),
            "Fixture must expose a persisted value for " + c.field());
        io.qameta.allure.Allure.addAttachment("قيمة فلتر " + c.label(), value);
        if (Set.of("row", "class").contains(c.field()))
          panel.choice("stage", a.prepared.ui().choices().get("stage"));
        if (c.field().equals("class")) panel.choice("row", a.prepared.ui().choices().get("row"));
        if (Set.of("row", "class").contains(c.field()))
          page.awaitNamesVisible(Set.of(a.name(), b.name()));
        if (choice(c.field())) panel.choice(c.field(), value);
        else panel.text(c.field(), value);
        page.awaitNameVisibility(a.name(), b.name());
        Assert.assertTrue(page.containsExact(a.name()));
        Assert.assertFalse(page.containsExact(b.name()));
      }
      Assert.assertEquals(fixtures.read(a.record), a.saved, "Filter must preserve all fields of A");
      Assert.assertEquals(fixtures.read(b.record), b.saved, "Filter must preserve all fields of B");
    } finally {
      reads.attach();
    }
  }
}
