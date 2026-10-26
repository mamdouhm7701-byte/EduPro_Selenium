package EduPro.Local;

import EduPro.Utilities.FiscalPeriods;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

@Test(groups = "local")
public class FiscalPeriodsTest {
  public void choosesLatestAvailableRangeRegardlessOfOrder() {
    Assert.assertEquals(
        FiscalPeriods.latest(List.of("2025", "الكل", "2026/2027", "2023")), "2026/2027");
  }

  public void selectsFuturePeriodWithoutHardCodingCurrentYear() {
    Assert.assertEquals(
        FiscalPeriods.latest(List.of("2026/2027", "2030/2031", "2029")), "2030/2031");
  }

  public void rejectsAllOnlyAndMalformedPeriods() {
    Assert.expectThrows(
        IllegalArgumentException.class,
        () -> FiscalPeriods.latest(List.of("الكل", "", "abc", "2027/2026")));
  }

  public void rejectsAnEmptyPeriodList() {
    Assert.expectThrows(IllegalArgumentException.class, () -> FiscalPeriods.latest(List.of()));
  }
}
