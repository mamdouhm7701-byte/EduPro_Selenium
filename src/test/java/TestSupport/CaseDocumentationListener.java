package TestSupport;

import io.qameta.allure.Allure;
import org.testng.*;

/** Runs immediately before a test body, after Allure has started its lifecycle. */
public final class CaseDocumentationListener implements IInvokedMethodListener {
  @Override
  public void beforeInvocation(IInvokedMethod invocation, ITestResult result) {
    if (!invocation.isTestMethod()
        || !java.util.Arrays.asList(result.getMethod().getGroups()).contains("ui")) return;
    CaseNarrative narrative = null;
    String module = null, screen = null;
    for (var parameter : result.getParameters()) {
      if (parameter instanceof DocumentedCase entry) {
        narrative = entry.narrative();
        module = entry.module();
        screen = entry.screen();
        break;
      }
    }
    if (module != null) {
      String selectedModule = module, selectedScreen = screen;
      Allure.getLifecycle()
          .updateTestCase(
              t -> {
                t.setFullName(
                    result.getTestClass().getName() + "." + result.getMethod().getMethodName());
                t.getLabels()
                    .removeIf(
                        label ->
                            java.util.Set.of("parentSuite", "suite", "subSuite")
                                .contains(label.getName()));
                t.getLabels()
                    .add(
                        new io.qameta.allure.model.Label()
                            .setName("parentSuite")
                            .setValue(selectedModule));
                t.getLabels()
                    .add(
                        new io.qameta.allure.model.Label()
                            .setName("suite")
                            .setValue(selectedScreen));
              });
      Allure.label("feature", selectedScreen);
    }
    if (narrative == null && !(result.getInstance() instanceof RuntimeCaseDocumentation)) {
      String key = result.getTestClass().getName() + "." + result.getMethod().getMethodName();
      narrative = CaseDescriptions.require(key);
    }
    if (narrative != null) {
      var contract = narrative;
      Allure.getLifecycle()
          .updateTestCase(
              t ->
                  t.setName(contract.id() + " — " + contract.title())
                      .setDescription(contract.text()));
      Allure.addAttachment("شرح الحالة ومتطلباتها وخطواتها والمتوقع", contract.text());
    }
  }

  @Override
  public void afterInvocation(IInvokedMethod invocation, ITestResult result) {
    if (invocation.isTestMethod()
        && result.getInstance() instanceof RuntimeCaseDocumentation
        && result.isSuccess()
        && !Boolean.TRUE.equals(result.getAttribute("edupro.runtimeNarrative"))) {
      result.setStatus(ITestResult.FAILURE);
      result.setThrowable(new AssertionError("Runtime case did not supply its narrative"));
    }
    if (result.getThrowable() != null) {
      if (invocation.isTestMethod() && result.getInstance() instanceof BaseTest test)
        test.recordFailure(result);
      else
        Allure.addAttachment("تفسير مبسط للفشل", FailureExplanation.explain(result.getThrowable()));
    }
  }
}
