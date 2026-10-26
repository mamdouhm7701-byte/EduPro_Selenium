package TestSupport;

import EduPro.Models.*;
import java.util.*;

public class DocumentFixtures {
  private final OwnedRecords fixtures;
  private final WorkContext context;
  private final ApiSession api;

  public DocumentFixtures(OwnedRecords fixtures, WorkContext context, ApiSession api) {
    this.fixtures = fixtures;
    this.context = context;
    this.api = api;
  }

  public DocumentData prepare(String kind, OwnedRecord record) {
    var fields = new LinkedHashMap<String, String>();
    var choices = new LinkedHashMap<String, String>();
    var dates = new LinkedHashMap<String, java.time.LocalDate>();
    String student = null, service = null, safe = null;
    switch (kind) {
      case "IncomeTransaction", "ExpenseTransaction" -> {
        boolean income = kind.equals("IncomeTransaction");
        var category =
            fixtures.createMaster(income ? "Incomes" : "Expenses", "transaction-category");
        choices.put(income ? "income" : "expense", category.name());
        safe = fixtures.createMaster("Safes", "transaction-safe").name();
        fields.put("value", "10");
      }
      case "CollectionVoucher",
          "PaymentVoucher",
          "StudentDiscount",
          "SalesInvoice",
          "ReturnInvoice",
          "DeservedFee" -> {
        var prepared = new MasterFixtures(fixtures, context).prepare("Student", "student-fixture");
        var ownedStudent = fixtures.createMaster("Students", "document-student", prepared.extras());
        if (kind.equals("DeservedFee") || kind.equals("ReturnInvoice"))
          fixtures.bindOwner(record, ownedStudent, "studentId");
        student = ownedStudent.name();
        if (kind.equals("CollectionVoucher") || kind.equals("PaymentVoucher")) {
          safe = fixtures.createMaster("Safes", "voucher-safe").name();
          fields.put("value", "10");
        }
        if (kind.equals("SalesInvoice")
            || kind.equals("DeservedFee")
            || kind.equals("ReturnInvoice")) {
          var category = fixtures.createMaster("ServicesCategories", "document-service-category");
          var ownedService =
              fixtures.createMaster(
                  "Services",
                  "document-service",
                  Map.of(
                      "serviceFees",
                      100,
                      "serviceCategoryId",
                      fixtures.awaitRecord(category).path("id").asInt(),
                      "isTaxable",
                      false));
          service = ownedService.name();
          if (kind.equals("ReturnInvoice")) {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("studentId", fixtures.read(ownedStudent).path("id").asInt());
            payload.put("paymentType", "credit");
            payload.put("transactionDate", context.startDate().plusDays(2).toString());
            payload.put("transactionTime", "12:00:00");
            payload.put("total", 100);
            payload.put("netBeforeTaxes", 100);
            payload.put("totalTaxes", 0);
            payload.put("net", 100);
            payload.put("invoicePayments", List.of());
            payload.put(
                "invoiceLines",
                List.of(
                    Map.of(
                        "lineSerial",
                        1,
                        "serviceId",
                        fixtures.read(ownedService).path("id").asInt(),
                        "price",
                        100,
                        "total",
                        100,
                        "net",
                        100,
                        "tax",
                        0,
                        "priceBeforeTax",
                        100)));
            var source =
                fixtures.createDocument("Invoices", "Invoices/sales", "return-source", payload);
            choices.put("invoiceCode", fixtures.read(source).path("code").asText());
          }
        }
        if (kind.equals("StudentDiscount")) {
          var discountData =
              new MasterFixtures(fixtures, context).prepare("Discount", "student-discount");
          var discount =
              fixtures.createMaster("Discounts", "student-discount-type", discountData.extras());
          choices.put("discountType", discount.name());
          fields.put("discountValue", "10");
        }
      }
      case "VacationRequest", "BenefitDeduction", "AdvancePayment" -> {
        var prepared =
            new MasterFixtures(fixtures, context).prepare("Employee", "employee-fixture");
        var extra = new LinkedHashMap<String, Object>(prepared.extras());
        OwnedRecord vacation = null;
        if (kind.equals("VacationRequest")) {
          vacation = fixtures.createMaster("TypesVacations", "request-vacation");
          extra.put(
              "vacationsBalances",
              List.of(
                  Map.of(
                      "vacationId",
                      fixtures.awaitRecord(vacation).path("id").asInt(),
                      "actualValue",
                      30,
                      "availableValue",
                      30,
                      "consumedValue",
                      0,
                      "postedValue",
                      0,
                      "fiscalYear",
                      Integer.toString(context.startDate().getYear()))));
        }
        var employee = fixtures.createMaster("Employees", "movement-employee", extra);
        choices.put("employee", employee.name());
        if (kind.equals("VacationRequest")) {
          var managerData = new LinkedHashMap<String, Object>(prepared.extras());
          managerData.put("isDepartment", true);
          var manager = fixtures.createMaster("Employees", "vacation-manager", managerData);
          choices.put("VacationType", vacation.name());
          choices.put("adoptedFrom", manager.name());
          dates.put("startVacationForm", context.startDate().plusDays(5));
          dates.put("endVacationAt", context.startDate().plusDays(5));
        } else if (kind.equals("BenefitDeduction")) {
          fixtures.bindOwner(record, employee, "employeeId");
          var item =
              fixtures.createMaster(
                  "SalaryItems",
                  "movement-benefit",
                  Map.of("itemType", "earning", "nature", "value"));
          choices.put("benefitsAndDeductionsTypes", "إستحقاقات");
          choices.put("benfits", item.name());
          int month = context.startDate().getMonthValue();
          String[] months = {
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر",
            "أكتوبر", "نوفمبر", "ديسمبر"
          };
          choices.put("fromMonth", month + " - " + months[month - 1]);
          choices.put("toMonth", month + " - " + months[month - 1]);
          fields.put("value", "25");
        } else {
          fields.put("advancePaymentValue", "100");
          fields.put("installmentsNumber", "1");
        }
      }
      case "PurchaseInvoice",
          "AdditionOrder",
          "ExchangeOrder",
          "StorageTransfer",
          "DamageAdjustment",
          "Stocktaking",
          "ShortageAdjustment",
          "OverflowAdjustment" -> {
        return new StockFixtures(fixtures, api, context).prepare(kind, record);
      }
      default -> throw new IllegalArgumentException("Unknown document kind: " + kind);
    }
    return new DocumentData(record.name(), fields, choices, dates, student, service, safe, null);
  }
}
