# Sheet coverage implementation plan

Goal: Add missing confirmed workbook cases screen by screen using existing Java21 Selenium POM and TestNG.
Spec: User-approved workbook and current explicit scope corrections.
Scope: No purchases, stores, inventory, shortage/overflow, temporary vouchers or accounting automation. Reference project read-only.
Architecture: UI actions in pages; assertions/owned data in TestSupport; manual IDs in groups/descriptions. Existing approved repository is the isolated deliverable; continue in place.

- [ ] Reconcile workbook IDs with code, distinguish partial coverage and policy/account blockers.
- [ ] General codes: ten cancel-add and ten bilingual persistence cases, each separate.
- [ ] Compile/local checks then focused live execution; preserve journals and original failures.
- [ ] Record verified outcomes without claiming all manual cases automated; continue subsequent eligible screens.

Review focus: absence proof after cancel; independent Arabic/English comparison; unique ownership; durable uncertainty before saves; dependency-safe cleanup.

First delivery evidence:20new workbook-linked core cases passed across initial/retry; user-prioritized fee conversion4business+1recovery-discovery cases5/5passed; explicit historical journal recovery passed; local4/4. Full implementation of remaining workbook cases is NOT complete. No new excluded-module automation. Independent read-only review found no Important/Critical issues after unique marker+owned student+detail hydration fix.
