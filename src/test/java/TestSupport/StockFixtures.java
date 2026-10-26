package TestSupport;

import EduPro.Models.*;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.*;

public class StockFixtures {
  private final OwnedRecords fixtures;
  private final ApiSession api;
  private final WorkContext context;

  public StockFixtures(OwnedRecords fixtures, ApiSession api, WorkContext context) {
    this.fixtures = fixtures;
    this.api = api;
    this.context = context;
  }

  public DocumentData prepare(String kind, OwnedRecord record) {
    JsonNode branch = api.get("Branches/" + context.branchId());
    int storeId = branch.path("stores").get(0).path("storeId").asInt();
    var stores = api.list("Stores");
    JsonNode source =
        stores.stream().filter(s -> s.path("id").asInt() == storeId).findFirst().orElseThrow();
    var choices = new LinkedHashMap<String, String>();
    int destinationStoreId = 0;
    if (kind.equals("StorageTransfer")) {
      var branchStores = new HashSet<Integer>();
      branch.path("stores").forEach(s -> branchStores.add(s.path("storeId").asInt()));
      if (branchStores.size() < 2)
        throw new org.testng.SkipException(
            "التحويل يحتاج مخزنين مرتبطين بالفرع المختار؛ اختَر فرعًا مناسبًا في إعدادات التشغيل دون تغيير إعدادات الفروع.");
      JsonNode destination =
          stores.stream()
              .filter(
                  s ->
                      branchStores.contains(s.path("id").asInt())
                          && s.path("id").asInt() != storeId)
              .findFirst()
              .orElseThrow();
      destinationStoreId = destination.path("id").asInt();
      choices.put("storeFrom", source.path("arabicName").asText());
      choices.put("storeTo", destination.path("arabicName").asText());
    } else choices.put("store", source.path("arabicName").asText());
    var unit = fixtures.createMaster("Units", "stock-unit", Map.of("conversionRates", List.of()));
    var category = fixtures.createMaster("ItemCategories", "stock-category");
    var itemData = new LinkedHashMap<String, Object>();
    itemData.put("mainUnitId", fixtures.read(unit).path("id").asInt());
    itemData.put("categoryId", fixtures.read(category).path("id").asInt());
    itemData.put(
        "mainUnitBarcode",
        "9"
            + Long.toString(Math.abs(UUID.randomUUID().getLeastSignificantBits()))
                .substring(0, 11));
    itemData.put("salesPrice", 20);
    itemData.put("minSalesPrice", 0);
    itemData.put("maxSalesPrice", 0);
    itemData.put("isTaxable", false);
    itemData.put("subUnits", List.of());
    itemData.put("components", List.of());
    itemData.put("additions", List.of());
    itemData.put("isStoreItem", true);
    itemData.put("type", "rawMaterial");
    var itemStores = new ArrayList<Map<String, Object>>();
    itemStores.add(
        Map.of("storeId", storeId, "openingBalance", 0, "minimumLimit", 0, "costPrice", 10));
    if (destinationStoreId > 0)
      itemStores.add(
          Map.of(
              "storeId",
              destinationStoreId,
              "openingBalance",
              0,
              "minimumLimit",
              0,
              "costPrice",
              10));
    itemData.put("stores", itemStores);
    for (String flag :
        List.of(
            "sales",
            "purch",
            "purchases",
            "returnSales",
            "returnPurch",
            "storageTransfer",
            "additionOrder",
            "exchangeOrder",
            "damageAdjustment")) itemData.put(flag, true);
    var item = fixtures.createMaster("Items", "stock-item", itemData);
    fixtures.bindOwner(record, item, "/lines/0/itemId");
    var saved = fixtures.read(item);
    OwnedRecord supplier = null;
    if (Set.of(
            "PurchaseInvoice",
            "AdditionOrder",
            "ExchangeOrder",
            "StorageTransfer",
            "DamageAdjustment")
        .contains(kind)) supplier = fixtures.createMaster("Suppliers", "stock-supplier");
    if (kind.equals("PurchaseInvoice")) choices.put("paymentType", "آجل");
    if (kind.equals("PurchaseInvoice") || kind.equals("AdditionOrder"))
      choices.put("supplier", supplier.name());
    if (Set.of("ExchangeOrder", "StorageTransfer", "DamageAdjustment").contains(kind)) {
      var receipt = new LinkedHashMap<String, Object>();
      receipt.put("transactionType", "additionOrder");
      receipt.put("paymentType", "credit");
      receipt.put("transactionDate", context.startDate().plusDays(2).toString());
      receipt.put("transactionTime", "12:00:00");
      receipt.put("storeId", storeId);
      receipt.put("dealerType", "supplier");
      receipt.put("dealerId", fixtures.read(supplier).path("id").asInt());
      receipt.put("total", 100);
      receipt.put("netBeforeTaxes", 100);
      receipt.put("net", 100);
      receipt.put(
          "lines",
          List.of(
              Map.of(
                  "lineSerial",
                  1,
                  "itemId",
                  saved.path("id").asInt(),
                  "storeId",
                  storeId,
                  "unitId",
                  saved.path("mainUnitId").asInt(),
                  "unitConversionRate",
                  1,
                  "quantity",
                  10,
                  "price",
                  10,
                  "costPrice",
                  10,
                  "total",
                  100,
                  "net",
                  100)));
      receipt.put("payments", List.of());
      receipt.put("taxes", List.of());
      receipt.put("expenses", List.of());
      fixtures.createDocument(
          "ItemTransactions/additionOrder",
          "ItemTransactions/additionOrder",
          "stock-receipt",
          receipt);
    }
    String student = null;
    if (kind.equals("ExchangeOrder")) {
      var preparedStudent =
          new MasterFixtures(fixtures, context).prepare("Student", "stock-student");
      student = fixtures.createMaster("Students", "stock-student", preparedStudent.extras()).name();
    }
    return new DocumentData(
        record.name(),
        new LinkedHashMap<>(),
        choices,
        new LinkedHashMap<>(),
        student,
        null,
        null,
        new StockLine(
            item.name(), saved.path("mainUnitBarcode").asText(), kind.equals("Stocktaking")));
  }
}
