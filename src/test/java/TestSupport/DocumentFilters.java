package TestSupport;

import EduPro.Models.DocumentData;
import EduPro.System_Modules.DocumentPage;
import EduPro.System_Modules.FilteredListPage;
import java.time.LocalDate;
import java.util.*;
import org.testng.Assert;
import org.testng.annotations.*;

public abstract class DocumentFilters extends DocumentScenarioTest {
  protected abstract String module();

  @DataProvider(name = "documentFilters")
  public Object[][] cases() throws Exception {
    try (var input =
        getClass().getClassLoader().getResourceAsStream("document-filter-cases.json")) {
      if (input == null) throw new IllegalStateException("Missing document filter catalog");
      var rows = new ArrayList<Object[]>();
      String selection = System.getProperty("edupro.caseIds", "");
      var ids = selection.isBlank() ? Set.<String>of() : Set.of(selection.split(","));
      for (var node : ApiSession.JSON.readTree(input))
        if (node.path("module").asText().equals(module())
            && (ids.isEmpty() || ids.contains(node.path("id").asText())))
          rows.add(new Object[] {ApiSession.JSON.treeToValue(node, DocumentFilterCase.class)});
      if (rows.isEmpty()) throw new IllegalStateException("No document filters for " + module());
      return rows.toArray(Object[][]::new);
    }
  }

  private void date(DocumentData data, LocalDate date, String kind) {
    String field =
        Set.of("SalesInvoice", "ReturnInvoice", "DeservedFee").contains(kind)
            ? "date"
            : "transactionDate";
    data.dates().put(field, date);
  }

  private String dateFilter(DocumentFilterCase c, boolean start) {
    return c.module().equals("FinancialMovements")
        ? (start ? "transactionDateFrom" : "transactionDateTo")
        : (start ? "fromDate" : "toDate");
  }

  @Test(
      groups = {"ui", "expanded", "filters"},
      dataProvider = "documentFilters")
  public void documentNumberDateAndReset(DocumentFilterCase c) throws Exception {
    var form =
        (DocumentPage)
            Class.forName("EduPro.System_Modules." + c.module() + "." + c.kind() + "Page")
                .getConstructor(
                    org.openqa.selenium.WebDriver.class, EduPro.Utilities.Settings.class)
                .newInstance(driver, settings);
    LocalDate day = context.startDate().plusDays(2);
    var a =
        create(
            form,
            c.kind(),
            c.endpoint(),
            "fa",
            data -> {
              if (!c.operation().equals("employee")) date(data, day, c.kind());
            });
    var savedA = fixtures.read(a);
    var b =
        create(
            form,
            c.kind(),
            c.endpoint(),
            "fb",
            data -> {
              if (!c.operation().equals("employee")) date(data, day.plusDays(1), c.kind());
            });
    var savedB = fixtures.read(b);
    if (c.operation().equals("employee")) {
      String
          nameA =
              api.get("Employees/" + savedA.path("employeeId").asInt()).path("arabicName").asText(),
          nameB =
              api.get("Employees/" + savedB.path("employeeId").asInt()).path("arabicName").asText();
      Assert.assertFalse(nameA.isBlank());
      Assert.assertFalse(nameB.isBlank());
      Assert.assertNotEquals(nameA, nameB);
      var page = new FilteredListPage(driver, settings, c.route());
      page.open();
      page.awaitTexts(Set.of(nameA, nameB), Set.of());
      new EduPro.Components.RecordList(driver, settings).applySearch(nameA);
      try {
        page.awaitTexts(Set.of(nameA), Set.of(nameB));
      } catch (org.openqa.selenium.TimeoutException failure) {
        Assert.fail(
            "لم يطبّق بحث الموظف النتيجة المتوقعة: يجب ظهور موظف A واستبعاد موظف B. راجع ثبات نص البحث والصورة؛ لا تعتبر ظهور النص نجاحًا للفلتر.",
            failure);
      }
      Assert.assertEquals(fixtures.read(a), savedA);
      Assert.assertEquals(fixtures.read(b), savedB);
      return;
    }
    Assert.assertEquals(
        savedA.path("transactionDate").asText().substring(0, 10),
        day.toString(),
        "Filter fixture A transaction date must persist before testing its range");
    Assert.assertEquals(
        savedB.path("transactionDate").asText().substring(0, 10),
        day.plusDays(1).toString(),
        "Filter fixture B transaction date must persist before testing its range");
    String codeA = savedA.path("code").asText(), codeB = savedB.path("code").asText();
    Assert.assertFalse(codeA.isBlank());
    Assert.assertFalse(codeB.isBlank());
    Assert.assertNotEquals(codeA, codeB, "Fixtures need different document numbers");
    io.qameta.allure.Allure.addAttachment(
        "أكواد وتواريخ بيانات الفلتر",
        "A=" + codeA + " في " + day + "؛ B=" + codeB + " في " + day.plusDays(1));
    var page = new FilteredListPage(driver, settings, c.route());
    page.open();
    page.awaitCodes(Set.of(codeA, codeB), Set.of());
    page.filters.show();
    switch (c.operation()) {
      case "number" -> {
        page.filters.text("transactionNumber", codeA);
        page.awaitCodes(Set.of(codeA), Set.of(codeB));
      }
      case "none" -> {
        String absent =
            Long.toString(Math.max(Long.parseLong(codeA), Long.parseLong(codeB)) + 1000000);
        Assert.assertTrue(
            api.findOwnedRecord(c.endpoint(), r -> r.path("code").asText().equals(absent)).isNull(),
            "Fixture precondition: the no-result code must be absent from the complete list");
        page.filters.text("transactionNumber", absent);
        page.awaitExactCodes(Set.of());
      }
      case "reset" -> {
        page.filters.text("transactionNumber", codeA);
        page.awaitCodes(Set.of(codeA), Set.of(codeB));
        page.filters.text("transactionNumber", "");
        page.awaitCodes(Set.of(codeA, codeB), Set.of());
      }
      case "from" -> {
        page.filters.date(dateFilter(c, true), day.plusDays(1));
        page.awaitCodes(Set.of(codeB), Set.of(codeA));
      }
      case "to" -> {
        page.filters.date(dateFilter(c, false), day);
        page.awaitCodes(Set.of(codeA), Set.of(codeB));
      }
      case "exact" -> {
        page.filters.date(dateFilter(c, true), day);
        page.filters.date(dateFilter(c, false), day);
        page.awaitCodes(Set.of(codeA), Set.of(codeB));
      }
      case "conflict" -> {
        page.filters.date(dateFilter(c, true), day.plusDays(1));
        page.filters.text("transactionNumber", codeA);
        page.awaitExactCodes(Set.of());
      }
      default -> throw new IllegalArgumentException(c.operation());
    }
    Assert.assertEquals(
        fixtures.read(a), savedA, "Filtering must preserve A and all its lines/links");
    Assert.assertEquals(
        fixtures.read(b), savedB, "Filtering must preserve B and all its lines/links");
  }
}
