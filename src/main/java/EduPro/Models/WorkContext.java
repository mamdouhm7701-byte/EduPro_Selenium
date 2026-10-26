package EduPro.Models;

import java.time.LocalDate;

public record WorkContext(
    String branchName,
    int branchId,
    String yearLabel,
    String fiscalYear,
    LocalDate startDate,
    LocalDate endDate) {}
