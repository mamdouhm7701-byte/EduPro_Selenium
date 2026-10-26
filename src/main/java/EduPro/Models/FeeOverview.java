package EduPro.Models;

import java.math.BigDecimal;

/** Values displayed for one independently identified fee in its overview row. */
public record FeeOverview(
    BigDecimal net, BigDecimal converted, BigDecimal remaining, String status) {}
