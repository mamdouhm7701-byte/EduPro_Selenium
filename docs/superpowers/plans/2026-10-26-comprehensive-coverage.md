# Comprehensive scoped coverage implementation plan

Goal: Substantial risk-based UI coverage across every authorized screen, with reproducible local/headless/remote/parallel execution.
Spec: User requests maximum meaningful coverage, executions, Java21 Selenium POM/CleanCode reference style; existing workbook1414 plus explicit fee-conversion business.
Scope: GeneralCodes,SchoolData,Items,HumanResources,EmployeeMovements,Invoices,FinancialMovements,Session only. No Purchases/Stores/Inventory/TemporaryVoucher/Accounting. Do not edit Plugin_ERP.
Architecture: Reuse named PageObjects. Add shared screen contracts only for genuinely common behaviors, field-specific validation cases from source, and focused fee business scenarios. Parallelize classes only; data providers remain sequential for each class-owned session. Unique fixtures and journals per method. RemoteWebDriver selected by validated Grid URL. Runner controls mode, browser, workers and isolated reports.
Ruling: Existing authorized isolated G:/EduPro_Selenium deliverable remains working repository. Current instruction is approval to implement/run; do not ask again for previously settled architecture. Remote endpoint requested asynchronously; independent local work continues.

- [ ] Runtime: failing offline tests for options/remote URL/config validation; add remote driver selection, explicit headed/headless flags, effective per-run worker count for all suites; verify local UI,headless,remote protocol,parallel.
- [ ] Inventory: reconcile workbook IDs and field rules; distinguish runtime blockers, unknown business policies and true unavailable controls; no silent pass/skip.
- [ ] Masters: cancel edit/delete, required names/fields, search/no-result/reset, persistence and unrelated-record isolation on all applicable screens, with independent data.
- [ ] Domain: expand student/guardian/employee link validation and item fields; fee conversion cancel,zero,over-remaining,repeat/full state, multiple services,discount consistency only with observed rules; financial allocations/business validation.
- [ ] Execute expanded suites; investigate failures; clean own data; assess coverage by business dimension rather than raw case count. Record exclusions and remote limitations honestly.
- [ ] Fresh independent review and final regression. Deliver updated source,run commands,coverage mapping and evidence.

Review focus: unsupported browser/URL must fail early; workers must affect full suites; no shared session with parallel methods; rejected saves retain uncertain writes; conversion must not be confused with payment; immutable original amounts; API only fixture/assertion/cleanup.

## Execution decisions confirmed in the conversation

- Work alone. Final review is a self-review; no agents are dispatched, including review agents.
- Remote execution is deferred by the user. Keep validated remote configuration and label live Grid verification unavailable; do not spend time provisioning Grid.
- Filters are an explicit priority: positive/exclusion datasets, no results/reset, individual fields and dependent selectors, document number and date boundaries, combined conditions, fee conversion state.
- A red required field with hidden validation text is a genuine UX finding when the test proves the record was rejected. Preserve the failure and evidence, rather than changing expected results or disabling the case.
- Current expected UI inventory:563cases. Workbook1546manualcases; source catalogs are code inventories, live results establish execution status. Do not equate manual NotRunwith automated outcomes.
