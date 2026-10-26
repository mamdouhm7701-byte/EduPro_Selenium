package TestSupport;

import org.testng.annotations.Test;

/** The ten general-code screens already have their own cancel-add/bilingual cases. */
public abstract class ExpandedMasterExtraScenarios extends ExpandedMasterScenarios {
  @Test(
      groups = {"ui", "expanded"},
      dataProvider = "coverage")
  public void cancelAdd(CoverageCase c) throws Exception {
    cancelAddAndVerify(page(c), c.kind(), c.endpoint());
  }

  @Test(
      groups = {"ui", "expanded"},
      dataProvider = "coverage")
  public void bilingual(CoverageCase c) throws Exception {
    preserveBilingualAndVerify(page(c), c.kind(), c.endpoint());
  }
}
