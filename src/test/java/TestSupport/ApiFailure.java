package TestSupport;

public final class ApiFailure extends IllegalStateException {
  private final int status;

  public ApiFailure(String method, String path, int status, String response) {
    super(method + " " + path + " returned " + status + ": " + response);
    this.status = status;
  }

  public int status() {
    return status;
  }
}
