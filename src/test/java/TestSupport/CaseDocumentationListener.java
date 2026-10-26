package TestSupport;

import io.qameta.allure.Allure;
import org.testng.*;

/** Runs immediately before a test body, after Allure has started its lifecycle. */
public final class CaseDocumentationListener implements IInvokedMethodListener {
  @Override
  public void beforeInvocation(IInvokedMethod invocation, ITestResult result) {
    if (!invocation.isTestMethod()) return;
    CaseNarrative narrative = null;
    String module = null, screen = null;
    for (var p : result.getParameters())
      if (p instanceof CoverageCase c) {
        narrative = c.narrative();
        module = c.module();
        screen = c.screen();
      }
    for (var p : result.getParameters())
      if (p instanceof DocumentCoverageCase c) {
        narrative = c.narrative();
        module = c.module();
        screen = c.screen();
      }
    for (var p : result.getParameters())
      if (p instanceof AdvancedMasterFilterCase c) {
        narrative = c.narrative();
        module = c.module();
        screen = c.screen();
      }
    for (var p : result.getParameters())
      if (p instanceof DocumentFilterCase c) {
        narrative = c.narrative();
        module = c.module();
        screen = c.screen();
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
    if (narrative == null) {
      String key = result.getTestClass().getName() + "." + result.getMethod().getMethodName();
      try (var input = getClass().getClassLoader().getResourceAsStream("case-descriptions.json")) {
        if (input != null) {
          var root = ApiSession.JSON.readTree(input);
          var entry = root.path(key);
          if (!entry.isMissingNode())
            narrative = ApiSession.JSON.treeToValue(entry, CaseNarrative.class);
        }
      } catch (java.io.IOException failure) {
        throw new IllegalStateException("Cannot read case documentation", failure);
      }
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
    if (result.getThrowable() != null) {
      Allure.addAttachment("تفسير مبسط للفشل", FailureExplanation.explain(result.getThrowable()));
      if (invocation.isTestMethod() && result.getInstance() instanceof BaseTest test)
        test.recordFailure(result);
    }
  }
}
