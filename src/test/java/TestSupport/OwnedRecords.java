package TestSupport;

import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.support.ui.FluentWait;

public class OwnedRecords implements AutoCloseable {
  private final ApiSession api;
  private final List<OwnedRecord> owned = new ArrayList<>();
  private final Set<OwnedRecord> confirmed = new HashSet<>();
  private final Set<OwnedRecord> uncertain = new HashSet<>();
  private final Set<OwnedRecord> unresolvedWrites = new HashSet<>();
  private final Map<OwnedRecord, Integer> ids = new HashMap<>();

  private record OwnerReference(String field, int id, OwnedRecord owner) {}

  private final Map<OwnedRecord, OwnerReference> references = new HashMap<>();
  private final Path journal;

  public OwnedRecords(ApiSession api) {
    this(api, Path.of("target", "fixture-journals", UUID.randomUUID() + ".json"));
  }

  private OwnedRecords(ApiSession api, Path journal) {
    this.api = api;
    this.journal = journal;
  }

  public static OwnedRecords loadForRecovery(ApiSession api, Path requested) {
    try {
      Path base = Path.of("target", "fixture-journals").toRealPath();
      Path journal = (requested.isAbsolute() ? requested : base.resolve(requested)).toRealPath();
      if (!journal.startsWith(base)
          || !journal.getFileName().toString().matches("[0-9a-f-]{36}\\.json"))
        throw new IllegalArgumentException("Recovery requires this project's fixture journal");
      JsonNode root = ApiSession.JSON.readTree(journal.toFile());
      if (root.isArray()) {
        String declared = System.getProperty("edupro.recovery.legacyContext", "");
        var current = api.journalContext();
        if (!declared.equals(current.get("branchId") + ":" + current.get("fiscalYear")))
          throw new IllegalArgumentException(
              "Legacy recovery requires an explicit matching branch:period declaration");
      } else if (!root.path("context").equals(ApiSession.JSON.valueToTree(api.journalContext())))
        throw new IllegalArgumentException(
            "Journal belongs to a different API, branch or fiscal period");
      var result = new OwnedRecords(api, journal);
      JsonNode entries = root.isArray() ? root : root.path("records");
      if (!entries.isArray()) throw new IllegalArgumentException("Invalid journal records");
      for (JsonNode entry : entries) {
        String endpoint = entry.path("endpoint").asText(),
            marker = entry.path("marker").asText(),
            name = entry.path("name").asText(),
            field = entry.path("identityField").asText("arabicName");
        if (!RecoveryScopes.allowed(endpoint)
            || !marker.matches("EDUPRO_AUTO_[0-9a-f]{12}")
            || !name.startsWith(marker + "_")
            || !Set.of("notes", "arabicName", "englishName", "/invoiceLines/0/notes")
                .contains(field))
          throw new IllegalArgumentException(
              "Journal identity or endpoint is outside the owned test scope");
        var record = new OwnedRecord(endpoint, name, marker, field);
        result.owned.add(record);
        if (entry.path("uncertain").asBoolean()) result.uncertain.add(record);
        if (entry.path("unresolvedWrites").asBoolean()) result.unresolvedWrites.add(record);
        int id = entry.path("id").asInt();
        if (id > 0) result.ids.put(record, id);
        if (entry.path("verified").asBoolean()) result.confirmed.add(record);
        if (entry.has("ownerField")) {
          String ownerField = entry.path("ownerField").asText(),
              ownerEndpoint = entry.path("ownerEndpoint").asText(),
              ownerMarker = entry.path("ownerMarker").asText();
          var expected =
              Map.of(
                  "employeeId", "Employees", "studentId", "Students", "/lines/0/itemId", "Items");
          int ownerId = entry.path("ownerId").asInt();
          if (!ownerEndpoint.equals(expected.get(ownerField))
              || ownerId <= 0
              || !ownerMarker.matches("EDUPRO_AUTO_[0-9a-f]{12}"))
            throw new IllegalArgumentException("Invalid ownership reference");
          var owner = new OwnedRecord(ownerEndpoint, ownerMarker + "_recovery", ownerMarker);
          result.ids.put(owner, ownerId);
          result.references.put(record, new OwnerReference(ownerField, ownerId, owner));
        }
      }
      return result;
    } catch (java.io.IOException error) {
      throw new IllegalStateException("Cannot read recovery journal", error);
    }
  }

  public int remainingCount() {
    return owned.size();
  }

  /** Explicit recovery after the original session ended; never called by normal teardown. */
  public List<String> reconcileForRecovery(Set<String> reviewedAbsentMarkers) {
    var evidence = new ArrayList<String>();
    for (var record : List.copyOf(owned)) {
      if (ids.containsKey(record)) continue;
      if (unresolvedWrites.contains(record)) {
        evidence.add(record.marker() + ": unresolved write outcomes retained");
        continue;
      }
      // read() completes pagination and rejects ambiguous matches before returning absence.
      JsonNode found = read(record);
      if (!found.isNull()) {
        captured(record, found.path("id").asInt());
        evidence.add(record.marker() + ": recovered owned id " + found.path("id").asInt());
      } else if (uncertain.contains(record) && reviewedAbsentMarkers.contains(record.marker())) {
        releaseUnwritten(record);
        evidence.add(record.marker() + ": reviewed ended session; complete collection is empty");
      } else evidence.add(record.marker() + ": no matching record; uncertainty unchanged");
    }
    return evidence;
  }

  public int ownedId(String endpoint, String name) {
    var record =
        owned.stream()
            .filter(r -> r.endpoint().equals(endpoint) && r.name().equals(name))
            .findFirst()
            .orElseThrow(
                () ->
                    new IllegalArgumentException(
                        "Expected dependency is not owned by this scenario"));
    JsonNode saved = read(record);
    if (!owns(record, saved))
      throw new IllegalStateException("Dependency ownership verification failed");
    return saved.path("id").asInt();
  }

  public void retainUncertainSave(OwnedRecord record) {
    uncertain.add(record);
    owned.remove(record);
    owned.add(record);
    persist();
  }

  public void retainUnresolvedWrites(OwnedRecord record) {
    unresolvedWrites.add(record);
    retainUncertainSave(record);
  }

  public OwnedRecord reserve(String endpoint, String purpose) {
    return reserve(endpoint, purpose, "arabicName");
  }

  public OwnedRecord reserve(String endpoint, String purpose, String identityField) {
    String marker = "EDUPRO_AUTO_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    OwnedRecord record = new OwnedRecord(endpoint, marker + "_" + purpose, marker, identityField);
    owned.add(record);
    persist();
    return record;
  }

  public OwnedRecord createMaster(String endpoint, String purpose) {
    return createMaster(endpoint, purpose, Map.of());
  }

  public void bindOwner(OwnedRecord document, OwnedRecord owner, String foreignKey) {
    JsonNode value = read(owner);
    if (value.isNull() || !owns(owner, value))
      throw new IllegalArgumentException("A verified owned dependency is required");
    references.put(document, new OwnerReference(foreignKey, value.path("id").asInt(), owner));
    persist();
  }

  public Map<String, Object> saveIdentity(OwnedRecord record) {
    var reference = references.get(record);
    return reference == null
        ? Map.of(
            "field",
            record.identityField(),
            "prefix",
            record.marker() + "_",
            "endpoint",
            record.endpoint())
        : Map.of(
            "field",
            reference.field(),
            "exact",
            Integer.toString(reference.id()),
            "endpoint",
            record.endpoint());
  }

  private boolean owns(OwnedRecord record, JsonNode value) {
    var reference = references.get(record);
    if (reference == null) {
      JsonNode identity = identity(record, value);
      return identity.asText().startsWith(record.marker() + "_");
    }
    JsonNode foreign =
        reference.field().startsWith("/")
            ? value.at(reference.field())
            : value.path(reference.field());
    if (foreign.asInt() != reference.id() || !owns(reference.owner(), read(reference.owner())))
      return false;
    // A converted fee can create several invoices for one owned student.
    // Require the independent conversion marker as well as its owned parent.
    return !record.identityField().equals("/invoiceLines/0/notes")
        || identity(record, value).asText().startsWith(record.marker() + "_");
  }

  private JsonNode identity(OwnedRecord record, JsonNode value) {
    if (Set.of("Invoices", "DeservedFees").contains(record.endpoint())
        && record.identityField().equals("/invoiceLines/0/notes")
        && value.at(record.identityField()).isMissingNode()
        && value.path("id").asInt() > 0) {
      // Invoice list responses deliberately omit invoiceLines; detail is required.
      return api.get(record.endpoint() + "/" + value.path("id").asInt()).at(record.identityField());
    }
    return record.identityField().startsWith("/")
        ? value.at(record.identityField())
        : value.path(record.identityField());
  }

  public OwnedRecord createMaster(String endpoint, String purpose, Map<String, Object> extras) {
    return createMaster(endpoint, purpose, extras, false);
  }

  public OwnedRecord createMasterWithIndependentNames(
      String endpoint, String purpose, Map<String, Object> extras) {
    return createMaster(endpoint, purpose, extras, true);
  }

  private OwnedRecord createMaster(
      String endpoint, String purpose, Map<String, Object> extras, boolean independentNames) {
    OwnedRecord record = reserve(endpoint, purpose);
    Map<String, Object> data = new LinkedHashMap<>(extras);
    data.put("arabicName", independentNames ? record.marker() + "_عربي" : record.name());
    data.put("englishName", independentNames ? record.marker() + "_English" : record.name());
    data.put("notes", record.marker());
    retainUncertainSave(record);
    JsonNode created;
    try {
      created = api.create(endpoint, data);
    } catch (ApiFailure rejected) {
      if (rejected.status() >= 400 && rejected.status() < 500) {
        uncertain.remove(record);
        releaseUnwritten(record);
      }
      throw rejected;
    }
    if (Set.of("students", "employees", "items").contains(endpoint.toLowerCase())) {
      int id = created.isNumber() ? created.asInt() : created.path("id").asInt();
      if (id > 0) {
        ids.put(record, id);
        persist();
      }
    }
    int savedId =
        created.isNumber() || created.isTextual()
            ? created.asInt()
            : created.path("id").asInt(created.path("data").path("id").asInt());
    if (savedId > 0) captured(record, savedId);
    else awaitRecord(record);
    return record;
  }

  public OwnedRecord createDocument(
      String readEndpoint, String writeEndpoint, String purpose, Map<String, Object> extras) {
    OwnedRecord record = reserve(readEndpoint, purpose, "notes");
    var payload = new LinkedHashMap<String, Object>(extras);
    payload.put("notes", record.name());
    retainUncertainSave(record);
    JsonNode response;
    try {
      response = api.create(writeEndpoint, payload);
    } catch (ApiFailure rejected) {
      if (rejected.status() >= 400 && rejected.status() < 500) {
        uncertain.remove(record);
        releaseUnwritten(record);
      }
      throw rejected;
    }
    int id =
        response.isNumber() || response.isTextual()
            ? response.asInt()
            : response.path("id").asInt();
    captured(record, id);
    return record;
  }

  public JsonNode read(OwnedRecord record) {
    if (ids.containsKey(record)) {
      int id = ids.get(record);
      try {
        return api.get(record.endpoint() + "/" + id);
      } catch (ApiFailure failure) {
        if (failure.status() == 500
            && Set.of("Invoices", "DeservedFees").contains(record.endpoint())
            && api.absentFromCompleteList(record.endpoint(), id)) return ApiSession.JSON.nullNode();
        throw failure;
      }
    }
    // Resolve the owned parent once per scan, not once per unrelated invoice.
    var reference = references.get(record);
    JsonNode parent = reference == null ? null : read(reference.owner());
    if (reference != null && !owns(reference.owner(), parent))
      throw new IllegalStateException("Recovery parent no longer belongs to this test");
    Map<Integer, JsonNode> details = new HashMap<>();
    JsonNode matched =
        api.findOwnedRecord(
            record.endpoint(),
            value -> {
              if (reference == null) return owns(record, value);
              if (record.endpoint().equals("DeservedFees") && !value.has("studentId")) {
                // The fee summary contains student names, but omits studentId and invoiceLines.
                // Narrow by the unique owned student's names before requesting any detail.
                if (!value.has("studentNameAr") || !value.has("studentNameEn"))
                  throw new IllegalStateException(
                      "Cannot establish fee ownership from this list shape");
                if (!value.path("studentNameAr").asText().equals(parent.path("arabicName").asText())
                    || !value
                        .path("studentNameEn")
                        .asText()
                        .equals(parent.path("englishName").asText())) return false;
                value = api.get(record.endpoint() + "/" + value.path("id").asInt());
                details.put(value.path("id").asInt(), value);
              }
              JsonNode foreign =
                  reference.field().startsWith("/")
                      ? value.at(reference.field())
                      : value.path(reference.field());
              if (foreign.asInt() != reference.id()) return false;
              return !record.identityField().equals("/invoiceLines/0/notes")
                  || identity(record, value).asText().startsWith(record.marker() + "_");
            });
    return details.getOrDefault(matched.path("id").asInt(), matched);
  }

  public void captured(OwnedRecord record, int id) {
    if (id <= 0) throw new IllegalArgumentException("A positive saved record id is required");
    ids.put(record, id);
    persist();
    JsonNode value =
        new FluentWait<>(record)
            .withTimeout(Duration.ofSeconds(20))
            .pollingEvery(Duration.ofMillis(350))
            .until(
                r -> {
                  JsonNode found = api.get(r.endpoint() + "/" + id);
                  return found.isNull() ? null : found;
                });
    if (!owns(record, value))
      throw new IllegalStateException("Captured id does not belong to this test record");
    uncertain.remove(record);
    if (confirmed.add(record)) {
      owned.remove(record);
      owned.add(record);
    }
    persist();
  }

  public void releaseUnwritten(OwnedRecord record) {
    if (confirmed.contains(record) || ids.containsKey(record))
      throw new IllegalStateException("Cannot abandon a saved record");
    uncertain.remove(record);
    owned.remove(record);
    persist();
  }

  public JsonNode awaitRecord(OwnedRecord record) {
    JsonNode value =
        new FluentWait<>(record)
            .withTimeout(Duration.ofSeconds(20))
            .pollingEvery(Duration.ofMillis(350))
            .until(
                r -> {
                  JsonNode found = read(r);
                  return found.isNull() ? null : found;
                });
    if (!owns(record, value) || value.path("id").asInt() <= 0)
      throw new IllegalStateException(
          "Resolved record identity must be verified before caching its id");
    ids.put(record, value.path("id").asInt());
    uncertain.remove(record);
    if (confirmed.add(record)) {
      owned.remove(record);
      owned.add(record);
    }
    persist();
    return value;
  }

  public void awaitDeleted(OwnedRecord record) {
    new FluentWait<>(record)
        .withTimeout(Duration.ofSeconds(20))
        .pollingEvery(Duration.ofMillis(350))
        .until(r -> read(r).isNull());
  }

  private void persist() {
    var entries =
        owned.stream()
            .map(
                r -> {
                  var entry = new LinkedHashMap<String, Object>();
                  entry.put("endpoint", r.endpoint());
                  entry.put("name", r.name());
                  entry.put("marker", r.marker());
                  entry.put("identityField", r.identityField());
                  entry.put("id", ids.getOrDefault(r, 0));
                  entry.put("verified", confirmed.contains(r));
                  entry.put("uncertain", uncertain.contains(r));
                  entry.put("unresolvedWrites", unresolvedWrites.contains(r));
                  var reference = references.get(r);
                  if (reference != null) {
                    entry.put("ownerField", reference.field());
                    entry.put("ownerId", reference.id());
                    entry.put("ownerEndpoint", reference.owner().endpoint());
                    entry.put("ownerMarker", reference.owner().marker());
                  }
                  return entry;
                })
            .toList();
    FixtureJournal.write(journal, api.journalContext(), entries);
  }

  @Override
  public void close() {
    List<Throwable> errors = new ArrayList<>();
    var reverse = new ArrayList<>(owned);
    Collections.reverse(reverse);
    for (var record : reverse) {
      try {
        if (unresolvedWrites.contains(record))
          throw new IllegalStateException(
              "Unresolved write outcomes require manual reconciliation; journal retained");
        JsonNode value = read(record);
        if (value.isNull() && uncertain.contains(record))
          throw new IllegalStateException(
              "Save outcome is uncertain; retain this record and its dependencies for recovery");
        if (value.isNull() && ids.containsKey(record) && !confirmed.contains(record))
          throw new IllegalStateException(
              "Saved id was never verified; recovery evidence must be retained");
        if (!value.isNull()) {
          if (!owns(record, value) || value.path("id").asInt() <= 0)
            throw new IllegalStateException("Ownership verification failed; cleanup refused");
          String deletePath = record.endpoint() + "/" + value.path("id").asInt();
          if (record.endpoint().equals("EmployeeBenefitsDeductions")) {
            int employeeId = value.path("employeeId").asInt();
            if (employeeId <= 0)
              throw new IllegalStateException(
                  "Employee movement cleanup requires its verified employee id");
            deletePath = record.endpoint() + "/" + employeeId + "/" + value.path("id").asInt();
          }
          api.delete(deletePath);
          awaitDeleted(record);
        }
        owned.remove(record);
        persist();
      } catch (RuntimeException e) {
        errors.add(e);
        break;
      }
    }
    if (!errors.isEmpty()) {
      var error = new AssertionError("Fixture cleanup failed; journal retained: " + journal);
      errors.forEach(error::addSuppressed);
      throw error;
    }
    try {
      Files.deleteIfExists(journal);
    } catch (java.io.IOException failure) {
      throw new IllegalStateException(
          "Cleanup finished but its journal could not be removed: " + journal, failure);
    }
  }
}
