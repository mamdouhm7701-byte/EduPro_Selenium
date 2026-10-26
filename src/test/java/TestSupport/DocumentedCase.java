package TestSupport;

/** Shared contract for parameterized manual/automation case descriptions. */
public interface DocumentedCase {
  String module();

  String screen();

  CaseNarrative narrative();
}
