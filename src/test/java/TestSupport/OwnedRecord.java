package TestSupport;

public record OwnedRecord(String endpoint, String name, String marker, String identityField) {
  public OwnedRecord(String endpoint, String name, String marker) {
    this(endpoint, name, marker, "arabicName");
  }
}
