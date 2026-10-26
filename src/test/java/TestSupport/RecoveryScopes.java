package TestSupport;

import java.util.Set;

final class RecoveryScopes {
  private static final Set<String> ENDPOINTS =
      Set.of(
          "Areas",
          "Banks",
          "Buses",
          "Classrooms",
          "CollectionVouchers",
          "Departments",
          "DeservedFees",
          "Discounts",
          "Divisions",
          "Drivers",
          "EmployeeBenefitsDeductions",
          "Employees",
          "Expenses",
          "ExpensesTransactions",
          "Guardians",
          "IncomeTransactions",
          "Incomes",
          "Invoices",
          "ItemCategories",
          "ItemTransactions/DamageAdjustment",
          "ItemTransactions/OverflowAdjustment",
          "ItemTransactions/ShortageAdjustment",
          "ItemTransactions/additionOrder",
          "ItemTransactions/exchangeOrder",
          "ItemTransactions/purch",
          "ItemTransactions/stocktaking",
          "ItemTransactions/storageTransfer",
          "Items",
          "Jobs",
          "MaritalStatuses",
          "Nationalities",
          "PaymentMethods",
          "PaymentVouchers",
          "Qualifications",
          "Religions",
          "RequestVacation",
          "Rows",
          "Safes",
          "SalaryItems",
          "Services",
          "ServicesCategories",
          "Stages",
          "Stores",
          "StudentDiscounts",
          "StudentStatuses",
          "Students",
          "Suppliers",
          "TypesVacations",
          "Units");

  static boolean allowed(String endpoint) {
    return ENDPOINTS.contains(endpoint);
  }
}
