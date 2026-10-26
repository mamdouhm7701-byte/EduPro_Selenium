package EduPro.Models;

/** A requested operation has no control in the current application screen. */
public final class UnavailableUiOperation extends IllegalStateException {
  public UnavailableUiOperation(String message) {
    super(message);
  }
}
