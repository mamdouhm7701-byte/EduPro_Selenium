package TestSupport;

import EduPro.Models.WorkContext;
import com.fasterxml.jackson.databind.JsonNode;
import io.qameta.allure.Allure;
import java.math.BigDecimal;
import java.util.*;
import org.testng.Assert;

/**
 * Each conversion reserves its generated invoice before the UI write, for dependency-safe recovery.
 */
public final class FeeConversionFixture {
  private final OwnedRecords fixtures;
  private final ApiSession api;
  private final OwnedRecord student, fee;
  private final int serviceId;
  private final Set<Integer> invoices = new HashSet<>();
  private OwnedRecord pendingInvoice;

  public FeeConversionFixture(OwnedRecords fixtures, ApiSession api, WorkContext context) {
    this(fixtures, api, context, null, context.startDate().plusDays(2));
  }

  public FeeConversionFixture(
      OwnedRecords fixtures,
      ApiSession api,
      WorkContext context,
      OwnedRecord sharedStudent,
      java.time.LocalDate date) {
    this.fixtures = fixtures;
    this.api = api;
    if (sharedStudent == null) {
      var prepared =
          new MasterFixtures(fixtures, context).prepare("Student", "fee-conversion-student");
      student = fixtures.createMaster("Students", "fee-conversion-student", prepared.extras());
    } else student = sharedStudent;
    var category = fixtures.createMaster("ServicesCategories", "fee-conversion-category");
    var service =
        fixtures.createMaster(
            "Services",
            "fee-conversion-service",
            Map.of(
                "serviceFees",
                100,
                "serviceCategoryId",
                fixtures.read(category).path("id").asInt(),
                "isTaxable",
                false));
    serviceId = fixtures.read(service).path("id").asInt();
    fee = fixtures.reserve("DeservedFees", "fee-conversion", "/invoiceLines/0/notes");
    var payload = new LinkedHashMap<String, Object>();
    payload.put("studentId", fixtures.read(student).path("id").asInt());
    payload.put("transactionDate", date.toString());
    payload.put("transactionTime", "12:00:00");
    payload.put("total", 100);
    payload.put("net", 100);
    payload.put("netBeforeTaxes", 100);
    payload.put("totalTaxes", 0);
    payload.put("discountValue", 0);
    payload.put(
        "invoiceLines",
        List.of(
            Map.of(
                "notes",
                fee.name(),
                "lineSerial",
                1,
                "serviceId",
                serviceId,
                "price",
                100,
                "total",
                100,
                "net",
                100,
                "priceBeforeTax",
                100,
                "tax",
                0,
                "discountValue",
                0)));
    fixtures.bindOwner(fee, student, "studentId");
    payload.put("notes", fee.name());
    fixtures.retainUncertainSave(fee);
    var created = api.create("DeservedFees", payload);
    fixtures.captured(fee, created.isNumber() ? created.asInt() : created.path("id").asInt());
  }

  public String studentName() {
    return student.name();
  }

  public OwnedRecord studentRecord() {
    return student;
  }

  public int feeId() {
    return fixtures.read(fee).path("id").asInt();
  }

  public String feeCode() {
    return fixtures.read(fee).path("code").asText();
  }

  public String feeMarker() {
    return fee.name();
  }

  public void assertClosed(boolean expected) {
    var value = fixtures.read(fee).path("isClosed");
    Assert.assertTrue(value.isBoolean(), "Fee closed flag must be present");
    Assert.assertEquals(value.asBoolean(), expected, "Persisted closed flag");
  }

  private List<JsonNode> links() {
    return api.list("DeservedFees/GetFeesInvoices?feeId=" + feeId());
  }

  public String beforeConversion() {
    pendingInvoice = fixtures.reserve("Invoices", "fee-generated-invoice", "/invoiceLines/0/notes");
    fixtures.bindOwner(pendingInvoice, student, "studentId");
    fixtures.retainUncertainSave(pendingInvoice);
    return pendingInvoice.name();
  }

  public void afterConversion(String amount) {
    var created =
        links().stream().filter(r -> !invoices.contains(r.path("salesId").asInt())).toList();
    Assert.assertEquals(created.size(), 1, "Exactly one new linked sales invoice per conversion");
    int id = created.getFirst().path("salesId").asInt();
    fixtures.captured(pendingInvoice, id);
    pendingInvoice = null;
    invoices.add(id);
    var saved = api.get("Invoices/" + id);
    Assert.assertEquals(
        saved.path("studentId").asInt(),
        fixtures.read(student).path("id").asInt(),
        "Converted invoice student");
    Assert.assertEquals(
        saved.path("invoiceLines").size(), 1, "Only the owned service is converted");
    Assert.assertEquals(
        saved.at("/invoiceLines/0/serviceId").asInt(), serviceId, "Converted service");
    number(saved.path("net"), amount, "Generated invoice net");
    number(saved.at("/invoiceLines/0/price"), amount, "Converted service amount");
    Allure.addAttachment("معرف فاتورة المبيعات الناتجة", Integer.toString(id));
  }

  public void recoverUncapturedInvoice(String amount) {
    var recovered = fixtures.awaitRecord(pendingInvoice);
    Assert.assertEquals(
        recovered.path("studentId").asInt(),
        fixtures.read(student).path("id").asInt(),
        "Recovered invoice student");
    number(recovered.path("net"), amount, "Recovered invoice amount");
    fixtures.captured(pendingInvoice, recovered.path("id").asInt());
    pendingInvoice = null;
  }

  public void releaseRejectedConversion(boolean definitelyUnwritten) {
    if (!definitelyUnwritten)
      throw new IllegalStateException(
          "Conversion outcome is uncertain; retain generated-invoice recovery entry");
    Assert.assertTrue(
        fixtures.read(pendingInvoice).isNull(),
        "Rejected conversion must not create its marked invoice");
    fixtures.releaseUnwritten(pendingInvoice);
    pendingInvoice = null;
  }

  public void assertAmounts(String converted, boolean full, int count) {
    var saved = fixtures.read(fee);
    number(saved.path("net"), "100", "Original fee amount remains100");
    BigDecimal convertedLines = BigDecimal.ZERO;
    for (var line : saved.path("invoiceLines")) {
      Assert.assertTrue(
          line.path("priceTrafficedValue").isNumber(),
          "Each fee line exposes its converted amount");
      convertedLines = convertedLines.add(line.path("priceTrafficedValue").decimalValue());
    }
    Assert.assertEquals(
        convertedLines.compareTo(new BigDecimal(converted)), 0, "Converted fee line total");
    Assert.assertEquals(saved.path("isConvertedToSale").asBoolean(), full, "Fully converted flag");
    Assert.assertEquals(links().size(), count, "Linked sales invoice count");
    BigDecimal total = BigDecimal.ZERO;
    for (var link : links())
      total =
          total.add(api.get("Invoices/" + link.path("salesId").asInt()).path("net").decimalValue());
    Assert.assertEquals(
        total.compareTo(new BigDecimal(converted)),
        0,
        "Sum of linked invoice net equals converted fee value");
  }

  private void number(JsonNode value, String expected, String message) {
    Assert.assertTrue(value.isNumber(), message + " must be present and numeric");
    Assert.assertEquals(value.decimalValue().compareTo(new BigDecimal(expected)), 0, message);
  }
}
