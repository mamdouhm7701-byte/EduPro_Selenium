package TestSupport;

import EduPro.Models.MasterData;
import EduPro.Models.WorkContext;
import java.util.*;

/** Required business dependencies for each master, all owned by the current scenario. */
public final class MasterFixtures {
  private final OwnedRecords fixtures;
  private final WorkContext context;

  public MasterFixtures(OwnedRecords fixtures, WorkContext context) {
    this.fixtures = fixtures;
    this.context = context;
  }

  public record Prepared(MasterData ui, Map<String, Object> extras) {}

  public Prepared prepare(String kind, String name) {
    MasterData ui = MasterData.named(name);
    Map<String, Object> extras = new LinkedHashMap<>();
    switch (kind) {
      case "Bank" -> {
        ui.field("accountNumber", "100200300");
        extras.put("accountNumber", "100200300");
      }
      case "PaymentMethod" ->
          dependency(
              ui, extras, "bankName", "bankId", fixtures.createMaster("Banks", "payment-bank"));
      case "Driver" ->
          dependency(ui, extras, "area", "areaId", fixtures.createMaster("Areas", "driver-area"));
      case "Bus" -> {
        var area = fixtures.createMaster("Areas", "bus-area");
        var driver = fixtures.createMaster("Drivers", "bus-driver", Map.of("areaId", id(area)));
        dependency(ui, extras, "area", "areaId", area);
        dependency(ui, extras, "driver", "driverId", driver);
        String plate = "AUTO" + UUID.randomUUID().toString().substring(0, 8);
        ui.field("plateNumber", plate).field("passengerCount", "20");
        extras.put("plateNumber", plate);
        extras.put("passengerCount", 20);
      }
      case "Discount" -> {
        var category = fixtures.createMaster("ServicesCategories", "discount-category");
        var service =
            fixtures.createMaster(
                "Services",
                "discount-service",
                Map.of("serviceCategoryId", id(category), "serviceFees", 100));
        ui.choice("discountType", "قيمه")
            .choice("service", service.name())
            .field("discountValue", "5");
        extras.put("valueType", "value");
        extras.put("value", 5);
        extras.put(
            "services",
            List.of(
                Map.of(
                    "serviceId",
                    id(service),
                    "arabicName",
                    service.name(),
                    "englishName",
                    service.name())));
      }
      case "Service" -> {
        dependency(
            ui,
            extras,
            "serviceCategory",
            "serviceCategoryId",
            fixtures.createMaster("ServicesCategories", "service-category"));
        ui.field("serviceFees", "100");
        extras.put("serviceFees", 100);
      }
      case "Stage" -> {
        ui.field("rowsCount", "12");
        extras.put("rowsCount", 12);
      }
      case "Row" ->
          dependency(
              ui,
              extras,
              "stage",
              "stageId",
              fixtures.createMaster("Stages", "row-stage", Map.of("rowsCount", 12)));
      case "Classroom" -> {
        var stage = fixtures.createMaster("Stages", "class-stage", Map.of("rowsCount", 12));
        var row = fixtures.createMaster("Rows", "class-row", Map.of("stageId", id(stage)));
        ui.choice("stage", stage.name()).choice("row", row.name()).field("studentsCount", "20");
        extras.put("stageId", id(stage));
        extras.put("row", id(row));
        extras.put("studentsCount", 20);
      }
      case "SalaryItem" -> {
        ui.choice("type", "إستحقاقات").choice("nature", "قيمة");
        extras.put("itemType", "earning");
        extras.put("nature", "value");
      }
      case "Guardian" -> {
        var nationality = fixtures.createMaster("Nationalities", "guardian-nat");
        dependency(ui, extras, "nationality", "nationalityId", nationality);
        String identity =
            "9"
                + Long.toString(Math.abs(UUID.randomUUID().getLeastSignificantBits()))
                    .substring(0, 9);
        ui.field("fatherIdentityNo", identity);
        extras.put("fatherIdentityNo", identity);
      }
      case "Employee" -> {
        ui.field("basicSalary", "1000").choice("gender", "ذكر");
        extras.put("basicSalary", 1000);
        extras.put("gender", "male");
        String[][] dependencies = {
          {"department", "departmentId", "Departments"},
          {"division", "divisionId", "Divisions"},
          {"qualification", "qualificationId", "Qualifications"},
          {"job", "jobId", "Jobs"},
          {"religion", "religionId", "Religions"},
          {"maritalStatus", "maritalStatusId", "MaritalStatuses"},
          {"nationality", "nationalityId", "Nationalities"}
        };
        for (String[] dep : dependencies)
          dependency(ui, extras, dep[0], dep[1], fixtures.createMaster(dep[2], "employee-dep"));
        extras.put("hireDate", context.startDate().toString());
        extras.put("salaryItems", List.of());
        extras.put("affiliateInformations", List.of());
        extras.put("vacationsBalances", List.of());
      }
      case "Student" -> {
        var nationality = fixtures.createMaster("Nationalities", "student-nat");
        var guardian =
            fixtures.createMaster(
                "Guardians",
                "student-guardian",
                Map.of(
                    "nationalityId",
                    id(nationality),
                    "fatherIdentityNo",
                    Long.toString(Math.abs(UUID.randomUUID().getLeastSignificantBits()))
                        .substring(0, 10)));
        var stage = fixtures.createMaster("Stages", "student-stage", Map.of("rowsCount", 12));
        var row = fixtures.createMaster("Rows", "student-row", Map.of("stageId", id(stage)));
        var classroom =
            fixtures.createMaster(
                "Classrooms",
                "student-class",
                Map.of("stageId", id(stage), "row", id(row), "studentsCount", 50));
        dependency(ui, extras, "nationality", "nationalityId", nationality);
        dependency(ui, extras, "guardians", "guardianId", guardian);
        dependency(ui, extras, "stage", "stageId", stage);
        dependency(ui, extras, "row", "row", row);
        dependency(ui, extras, "classRoom", "classroomId", classroom);
        String mobile =
            "05"
                + Long.toString(Math.abs(UUID.randomUUID().getLeastSignificantBits()))
                    .substring(0, 8);
        String identity =
            Long.toString(Math.abs(UUID.randomUUID().getLeastSignificantBits())).substring(0, 12);
        ui.field("idNumber", identity);
        extras.put("identityNumber", identity);
        ui.field("phone", mobile)
            .field("birthDate", "2015-01-15")
            .field("registrationDate", context.startDate().plusDays(1).toString())
            .choice("gender", "ذكر")
            .choice("guardianRelationship", "الأب");
        extras.put("mobileNumber", mobile);
        extras.put("birthDate", "2015-01-15");
        extras.put("registrationDate", context.startDate().plusDays(1).toString());
        extras.put("guardianRelationship", "father");
        extras.put("gender", "male");
        extras.put("services", List.of());
        extras.put("discounts", List.of());
        extras.put("studentApplicableDiscount", List.of());
      }
      case "Item" -> {
        dependency(
            ui,
            extras,
            "mainUnit",
            "mainUnitId",
            fixtures.createMaster("Units", "item-unit", Map.of("conversionRates", List.of())));
        dependency(
            ui,
            extras,
            "category",
            "categoryId",
            fixtures.createMaster("ItemCategories", "item-category"));
        String barcode =
            "9"
                + Long.toString(Math.abs(UUID.randomUUID().getLeastSignificantBits()))
                    .substring(0, 11);
        ui.field("barcode", barcode)
            .field("salesPrice", "20")
            .field("minSalesPrice", "0")
            .field("maxSalesPrice", "0");
        extras.put("mainUnitBarcode", barcode);
        extras.put("salesPrice", 20);
        extras.put("minSalesPrice", 0);
        extras.put("maxSalesPrice", 0);
        var store = fixtures.createMaster("Stores", "item-store");
        ui.choice("store", store.name())
            .field("openingBalance", "0")
            .field("minimumLimit", "0")
            .field("costPrice", "10");
        extras.put("isStoreItem", true);
        extras.put("isTaxable", false);
        extras.put("subUnits", List.of());
        extras.put(
            "stores",
            List.of(
                Map.of(
                    "storeId",
                    id(store),
                    "openingBalance",
                    0,
                    "minimumLimit",
                    0,
                    "costPrice",
                    10)));
        extras.put("components", List.of());
        extras.put("additions", List.of());
      }
      default -> {}
    }
    return new Prepared(ui, extras);
  }

  private int id(OwnedRecord record) {
    return fixtures.awaitRecord(record).path("id").asInt();
  }

  private void dependency(
      MasterData ui,
      Map<String, Object> extras,
      String field,
      String property,
      OwnedRecord record) {
    ui.choice(field, record.name());
    extras.put(property, id(record));
  }
}
