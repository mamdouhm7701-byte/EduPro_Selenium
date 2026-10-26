package EduPro.Tests;

import EduPro.Models.WorkContext;
import EduPro.System_Modules.Login.SessionContextPage;
import TestSupport.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SessionContextTest extends BaseTest {
  @Test(
      groups = {"ui", "retry-safe"},
      description = "اختيار الفرع وأحدث سنة مالية والتحقق من ثباتهما بعد التحديث")
  public void selectedBranchAndLatestYearPersistAfterReload() {
    Assert.assertEquals(context.branchName(), settings.branch());
    Assert.assertTrue(context.branchId() > 0);
    Assert.assertEquals(
        context.fiscalYear(),
        context.yearLabel(),
        "API and UI must use the same full fiscal-period value");
    WorkContext reloaded =
        new SessionContextPage(driver, settings).readAndVerifyLatest(settings.branch());
    Assert.assertEquals(reloaded, context);
  }
}
