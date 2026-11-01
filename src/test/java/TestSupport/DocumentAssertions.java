package TestSupport;

import EduPro.Models.DocumentData;
import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.util.Set;
import org.testng.Assert;

/**
 * Expected business values come from this scenario's prepared dependencies, not the saved response.
 */
public final class DocumentAssertions {
  private DocumentAssertions() {}

  public static void verify(
      String kind, DocumentData input, JsonNode saved, OwnedRecords fixtures) {
    verify(kind, input, saved, fixtures, "1", "25");
  }

  public static void verify(
      String kind,
      DocumentData input,
      JsonNode saved,
      OwnedRecords fixtures,
      String quantity,
      String benefit) {
    if (input.choices().containsKey("employee"))
      Assert.assertEquals(
          saved.path("employeeId").asInt(),
          fixtures.ownedId("Employees", input.choices().get("employee")),
          "Saved employee");
    if (input.student() != null)
      Assert.assertEquals(
          saved.path(kind.equals("ExchangeOrder") ? "dealerId" : "studentId").asInt(),
          fixtures.ownedId("Students", input.student()),
          "Saved student");
    if (Set.of("SalesInvoice", "DeservedFee", "ReturnInvoice").contains(kind)) {
      Assert.assertEquals(
          saved.path("invoiceLines").size(), 1, "Exactly the prepared service line is saved");
      number(saved.path("total"), "100", "Invoice gross total");
      number(saved.path("net"), "100", "Invoice net total");
      if (input.service() != null)
        Assert.assertEquals(
            saved.at("/invoiceLines/0/serviceId").asInt(),
            fixtures.ownedId("Services", input.service()),
            "Saved service");
      number(saved.at("/invoiceLines/0/price"), "100", "Service price");
    }
    if (input.stockLine() != null) {
      Assert.assertEquals(saved.path("lines").size(), 1, "Exactly the owned item line is saved");
      Assert.assertEquals(
          saved.at("/lines/0/itemId").asInt(),
          fixtures.ownedId("Items", input.stockLine().itemName()),
          "Saved stock item");
      number(
          saved.at(
              input.stockLine().stocktaking() ? "/lines/0/actualQuantity" : "/lines/0/quantity"),
          quantity,
          "Saved item quantity");
    }
    if (kind.equals("BenefitDeduction")) number(saved.path("value"), benefit, "Benefit amount");
    if (kind.equals("AdvancePayment")) number(saved.path("total"), "100", "Advance amount");
    if (Set.of("IncomeTransaction", "ExpenseTransaction", "CollectionVoucher", "PaymentVoucher")
        .contains(kind)) {
      String field =
          Set.of("CollectionVoucher", "PaymentVoucher").contains(kind) ? "voucherValue" : "value";
      number(saved.path(field), "10", "Financial document amount");
      if (input.safe() != null)
        verifyCashPayment(saved, fixtures.ownedId("Safes", input.safe()), "10");
      if (input.choices().containsKey("income"))
        Assert.assertEquals(
            saved.path("incomeId").asInt(),
            fixtures.ownedId("Incomes", input.choices().get("income")),
            "Saved income category");
      if (input.choices().containsKey("expense"))
        Assert.assertEquals(
            saved.path("expenseId").asInt(),
            fixtures.ownedId("Expenses", input.choices().get("expense")),
            "Saved expense category");
    }
  }

  static void verifyCashPayment(JsonNode saved, int safeId, String amount) {
    var payments = saved.path("payments");
    Assert.assertTrue(payments.isArray(), "Saved cash payment lines must be present");
    Assert.assertEquals(payments.size(), 1, "Exactly the prepared cash payment is saved");
    Assert.assertEquals(payments.get(0).path("safeId").asInt(), safeId, "Saved payment safe");
    number(payments.get(0).path("value"), amount, "Saved cash payment amount");
  }

  private static void number(JsonNode actual, String expected, String message) {
    Assert.assertTrue(actual.isNumber(), message + " must be numeric, received: " + actual);
    Assert.assertEquals(actual.decimalValue().compareTo(new BigDecimal(expected)), 0, message);
  }
}
