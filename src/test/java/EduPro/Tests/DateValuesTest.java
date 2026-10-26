package EduPro.Tests;

import EduPro.Utilities.DateValues;
import java.time.LocalDate;
import org.testng.Assert;
import org.testng.annotations.*;

public class DateValuesTest {
  @DataProvider(name = "displayedDates")
  public Object[][] dates() {
    return new Object[][] {
      {"2015/1/15", true},
      {"2015/01/15", true},
      {"2015-01-15", true},
      {"15/\u200f1/\u200f2015", true},
      {"15/1/2015", true},
      {"1/15/2015", false},
      {"14/1/2015", false},
      {"2015/1/16", false},
      {"2015/2/30", false},
      {"", false},
      {null, false}
    };
  }

  @Test(groups = "local", dataProvider = "displayedDates")
  public void dateValueMatchesCalendarDay(String displayed, boolean expected) {
    Assert.assertEquals(DateValues.represents(displayed, LocalDate.of(2015, 1, 15)), expected);
  }
}
