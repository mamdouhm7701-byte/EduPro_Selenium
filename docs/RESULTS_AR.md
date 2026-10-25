# نتائج التشغيل الفعلية

الملخص الحالي **154 حالة ناجحة** يمثل أحدث محاولات متعددة، وليس تشغيلًا شاملًا جديدًا واحدًا لكل الحالات على آخر نسخة. مصدر كل حالة في `target/runs/sheet-delivery-latest/origins.json`. استُبعد سند القبض المؤقت بالكامل بطلب المستخدم، كما استُبعدت المشتريات والمخازن والجرد من التشغيل الحالي. الملفات التاريخية لا تعني أن هذه الشاشات مشمولة الآن.

دفعة الشيت الجديدة: **20 حالة** عبر عشر شاشات للأكواد العامة (إلغاء الإضافة وحفظ العربي والإنجليزي مستقلين). نجحت18في التشغيل الأول ثم الحالتان الباقيتان في إعادة التحقق. لا تعادل هذه الدفعة أتمتة1414حالة الشيت؛ الخريطة التفصيلية في `MANUAL_AUTOMATION_MAP.csv` تفرق بين الكود الجزئي والباقي والعمليات المؤجلة.

الرسوم المستحقة: **5/5 ناجحة في تشغيل مستقل نهائي** `fees-business-release` على النسخة الأخيرة: جديد0/متبقي100؛ تحويل جزئي40/متبقي60؛ كلي100/متبقي0؛ استكمال60بعد40مع فاتورتين مجموعهما100؛ واكتشاف الفاتورة الثانية بعلامتها عندما لم يسجل معرفها بالطريق المعتاد. قورنت المبالغ والطالب والخدمة والفواتير المرتبطة وحالة الاستعراض. هذا تحويل إلى مبيعات، وليس تحصيلًا بسند قبض.

استرجاع السجلات التجريبية المحددة: **1/1 ناجح** في `sheet-recovery`، و**1/1 ناجح** في `fees-uncaptured-recovery`. الفحوص المحلية النهائية **4/4 ناجحة**. جرى فحص سجلات التنظيف بعد انتهاء جميع الاختبارات؛ لا تستخدم `mvn clean` لحذف الأدلة.

الحدود: حالات الرواتب القديمة للعرض فقط؛ قواعد الخصم والضريبة متعددة الخدمات وعكس تحويل الرسوم ليست مثبتة بهذه الحالات الخمس. الحسابات العامة خارج النطاق. لا تعديل لمشروع المرجع Plugin_ERP.

مصدر الأدلة: `G:\EduPro_Selenium\target\runs\sheet-delivery-latest\allure-results`. تاريخ إنشاء التقرير: 2026-10-26 00:12:19 +03:00.

هذه نتائج الحالات الموجودة في التشغيل المحدد فقط؛ لا تشمل تلقائيًا حالات لم تُشغّل. الخطأ أو التجاوز لا يُحسب نجاحًا. راجع أيضًا أخطاء Before/After في سجل Maven؛ نجاح جسم الحالة لا يلغي فشل التنظيف.

| الحالة | العدد |
|---|---:|
| ناجح | 154 |
| فشل تحقق | 0 |
| خطأ أثناء التنفيذ | 0 |
| متجاوز | 0 |
| غير محدد | 0 |

| الاختبار | النتيجة | سبب الفشل أو التجاوز |
|---|---|---|
| `EduPro.Tests.EmployeeMovements.AdvancePaymentTest.addAdvancePayment` | ناجح |  |
| `EduPro.Tests.EmployeeMovements.AdvancePaymentTest.deleteAdvancePayment` | ناجح |  |
| `EduPro.Tests.EmployeeMovements.AdvancePaymentTest.editAdvancePayment` | ناجح |  |
| `EduPro.Tests.EmployeeMovements.BenefitDeductionTest.addBenefitDeduction` | ناجح |  |
| `EduPro.Tests.EmployeeMovements.BenefitDeductionTest.deleteBenefitDeduction` | ناجح |  |
| `EduPro.Tests.EmployeeMovements.BenefitDeductionTest.editBenefitDeduction` | ناجح |  |
| `EduPro.Tests.EmployeeMovements.PayrollOverviewTest.calculationExposesEmployeeAndPeriodScopes` | ناجح |  |
| `EduPro.Tests.EmployeeMovements.PayrollOverviewTest.payrollResultsExposeEmployeeAndSalaryColumns` | ناجح |  |
| `EduPro.Tests.EmployeeMovements.VacationRequestTest.addVacationRequest` | ناجح |  |
| `EduPro.Tests.EmployeeMovements.VacationRequestTest.deleteVacationRequest` | ناجح |  |
| `EduPro.Tests.EmployeeMovements.VacationRequestTest.editVacationRequest` | ناجح |  |
| `EduPro.Tests.FinancialMovements.CollectionVoucherTest.addCollectionVoucher` | ناجح |  |
| `EduPro.Tests.FinancialMovements.CollectionVoucherTest.deleteCollectionVoucher` | ناجح |  |
| `EduPro.Tests.FinancialMovements.CollectionVoucherTest.editCollectionVoucher` | ناجح |  |
| `EduPro.Tests.FinancialMovements.ExpenseTransactionTest.addExpenseTransaction` | ناجح |  |
| `EduPro.Tests.FinancialMovements.ExpenseTransactionTest.deleteExpenseTransaction` | ناجح |  |
| `EduPro.Tests.FinancialMovements.ExpenseTransactionTest.editExpenseTransaction` | ناجح |  |
| `EduPro.Tests.FinancialMovements.IncomeTransactionTest.addIncomeTransaction` | ناجح |  |
| `EduPro.Tests.FinancialMovements.IncomeTransactionTest.deleteIncomeTransaction` | ناجح |  |
| `EduPro.Tests.FinancialMovements.IncomeTransactionTest.editIncomeTransaction` | ناجح |  |
| `EduPro.Tests.FinancialMovements.PaymentVoucherTest.addPaymentVoucher` | ناجح |  |
| `EduPro.Tests.FinancialMovements.PaymentVoucherTest.deletePaymentVoucher` | ناجح |  |
| `EduPro.Tests.FinancialMovements.PaymentVoucherTest.editPaymentVoucher` | ناجح |  |
| `EduPro.Tests.FinancialMovements.StudentDiscountTest.addStudentDiscount` | ناجح |  |
| `EduPro.Tests.FinancialMovements.StudentDiscountTest.deleteStudentDiscount` | ناجح |  |
| `EduPro.Tests.FinancialMovements.StudentDiscountTest.editStudentDiscount` | ناجح |  |
| `EduPro.Tests.GeneralCodes.AreaTest.addArea` | ناجح |  |
| `EduPro.Tests.GeneralCodes.AreaTest.cancelAddArea` | ناجح |  |
| `EduPro.Tests.GeneralCodes.AreaTest.deleteArea` | ناجح |  |
| `EduPro.Tests.GeneralCodes.AreaTest.editArea` | ناجح |  |
| `EduPro.Tests.GeneralCodes.AreaTest.preserveBilingualArea` | ناجح |  |
| `EduPro.Tests.GeneralCodes.BankTest.addBank` | ناجح |  |
| `EduPro.Tests.GeneralCodes.BankTest.cancelAddBank` | ناجح |  |
| `EduPro.Tests.GeneralCodes.BankTest.deleteBank` | ناجح |  |
| `EduPro.Tests.GeneralCodes.BankTest.editBank` | ناجح |  |
| `EduPro.Tests.GeneralCodes.BankTest.preserveBilingualBank` | ناجح |  |
| `EduPro.Tests.GeneralCodes.BusTest.addBus` | ناجح |  |
| `EduPro.Tests.GeneralCodes.BusTest.cancelAddBus` | ناجح |  |
| `EduPro.Tests.GeneralCodes.BusTest.deleteBus` | ناجح |  |
| `EduPro.Tests.GeneralCodes.BusTest.editBus` | ناجح |  |
| `EduPro.Tests.GeneralCodes.BusTest.preserveBilingualBus` | ناجح |  |
| `EduPro.Tests.GeneralCodes.DiscountTest.addDiscount` | ناجح |  |
| `EduPro.Tests.GeneralCodes.DiscountTest.cancelAddDiscount` | ناجح |  |
| `EduPro.Tests.GeneralCodes.DiscountTest.deleteDiscount` | ناجح |  |
| `EduPro.Tests.GeneralCodes.DiscountTest.editDiscount` | ناجح |  |
| `EduPro.Tests.GeneralCodes.DiscountTest.preserveBilingualDiscount` | ناجح |  |
| `EduPro.Tests.GeneralCodes.DriverTest.addDriver` | ناجح |  |
| `EduPro.Tests.GeneralCodes.DriverTest.cancelAddDriver` | ناجح |  |
| `EduPro.Tests.GeneralCodes.DriverTest.deleteDriver` | ناجح |  |
| `EduPro.Tests.GeneralCodes.DriverTest.editDriver` | ناجح |  |
| `EduPro.Tests.GeneralCodes.DriverTest.preserveBilingualDriver` | ناجح |  |
| `EduPro.Tests.GeneralCodes.ExpenseTest.addExpense` | ناجح |  |
| `EduPro.Tests.GeneralCodes.ExpenseTest.cancelAddExpense` | ناجح |  |
| `EduPro.Tests.GeneralCodes.ExpenseTest.deleteExpense` | ناجح |  |
| `EduPro.Tests.GeneralCodes.ExpenseTest.editExpense` | ناجح |  |
| `EduPro.Tests.GeneralCodes.ExpenseTest.preserveBilingualExpense` | ناجح |  |
| `EduPro.Tests.GeneralCodes.IncomeTest.addIncome` | ناجح |  |
| `EduPro.Tests.GeneralCodes.IncomeTest.cancelAddIncome` | ناجح |  |
| `EduPro.Tests.GeneralCodes.IncomeTest.deleteIncome` | ناجح |  |
| `EduPro.Tests.GeneralCodes.IncomeTest.editIncome` | ناجح |  |
| `EduPro.Tests.GeneralCodes.IncomeTest.preserveBilingualIncome` | ناجح |  |
| `EduPro.Tests.GeneralCodes.PaymentMethodTest.addPaymentMethod` | ناجح |  |
| `EduPro.Tests.GeneralCodes.PaymentMethodTest.cancelAddPaymentMethod` | ناجح |  |
| `EduPro.Tests.GeneralCodes.PaymentMethodTest.deletePaymentMethod` | ناجح |  |
| `EduPro.Tests.GeneralCodes.PaymentMethodTest.editPaymentMethod` | ناجح |  |
| `EduPro.Tests.GeneralCodes.PaymentMethodTest.preserveBilingualPaymentMethod` | ناجح |  |
| `EduPro.Tests.GeneralCodes.SafeTest.addSafe` | ناجح |  |
| `EduPro.Tests.GeneralCodes.SafeTest.cancelAddSafe` | ناجح |  |
| `EduPro.Tests.GeneralCodes.SafeTest.deleteSafe` | ناجح |  |
| `EduPro.Tests.GeneralCodes.SafeTest.editSafe` | ناجح |  |
| `EduPro.Tests.GeneralCodes.SafeTest.preserveBilingualSafe` | ناجح |  |
| `EduPro.Tests.GeneralCodes.SupplierTest.addSupplier` | ناجح |  |
| `EduPro.Tests.GeneralCodes.SupplierTest.cancelAddSupplier` | ناجح |  |
| `EduPro.Tests.GeneralCodes.SupplierTest.deleteSupplier` | ناجح |  |
| `EduPro.Tests.GeneralCodes.SupplierTest.editSupplier` | ناجح |  |
| `EduPro.Tests.GeneralCodes.SupplierTest.preserveBilingualSupplier` | ناجح |  |
| `EduPro.Tests.HumanResources.DepartmentTest.addDepartment` | ناجح |  |
| `EduPro.Tests.HumanResources.DepartmentTest.deleteDepartment` | ناجح |  |
| `EduPro.Tests.HumanResources.DepartmentTest.editDepartment` | ناجح |  |
| `EduPro.Tests.HumanResources.EmployeeTest.addEmployee` | ناجح |  |
| `EduPro.Tests.HumanResources.EmployeeTest.deleteEmployee` | ناجح |  |
| `EduPro.Tests.HumanResources.EmployeeTest.editEmployee` | ناجح |  |
| `EduPro.Tests.HumanResources.JobTest.addJob` | ناجح |  |
| `EduPro.Tests.HumanResources.JobTest.deleteJob` | ناجح |  |
| `EduPro.Tests.HumanResources.JobTest.editJob` | ناجح |  |
| `EduPro.Tests.HumanResources.MaritalStatusTest.addMaritalStatus` | ناجح |  |
| `EduPro.Tests.HumanResources.MaritalStatusTest.deleteMaritalStatus` | ناجح |  |
| `EduPro.Tests.HumanResources.MaritalStatusTest.editMaritalStatus` | ناجح |  |
| `EduPro.Tests.HumanResources.QualificationTest.addQualification` | ناجح |  |
| `EduPro.Tests.HumanResources.QualificationTest.deleteQualification` | ناجح |  |
| `EduPro.Tests.HumanResources.QualificationTest.editQualification` | ناجح |  |
| `EduPro.Tests.HumanResources.ReligionTest.addReligion` | ناجح |  |
| `EduPro.Tests.HumanResources.ReligionTest.deleteReligion` | ناجح |  |
| `EduPro.Tests.HumanResources.ReligionTest.editReligion` | ناجح |  |
| `EduPro.Tests.HumanResources.SalaryItemTest.addSalaryItem` | ناجح |  |
| `EduPro.Tests.HumanResources.SalaryItemTest.deleteSalaryItem` | ناجح |  |
| `EduPro.Tests.HumanResources.SalaryItemTest.editSalaryItem` | ناجح |  |
| `EduPro.Tests.HumanResources.SectionTest.addSection` | ناجح |  |
| `EduPro.Tests.HumanResources.SectionTest.deleteSection` | ناجح |  |
| `EduPro.Tests.HumanResources.SectionTest.editSection` | ناجح |  |
| `EduPro.Tests.HumanResources.VacationTypeTest.addVacationType` | ناجح |  |
| `EduPro.Tests.HumanResources.VacationTypeTest.deleteVacationType` | ناجح |  |
| `EduPro.Tests.HumanResources.VacationTypeTest.editVacationType` | ناجح |  |
| `EduPro.Tests.Invoices.DeservedFeeConversionTest.completeRemainingAfterPartialConversion` | ناجح |  |
| `EduPro.Tests.Invoices.DeservedFeeConversionTest.fullyConvertFeeToSales` | ناجح |  |
| `EduPro.Tests.Invoices.DeservedFeeConversionTest.newFeeHasNoInvoiceAndFullRemaining` | ناجح |  |
| `EduPro.Tests.Invoices.DeservedFeeConversionTest.partiallyConvertFeeToSales` | ناجح |  |
| `EduPro.Tests.Invoices.DeservedFeeConversionTest.recoverUncapturedSecondInvoice` | ناجح |  |
| `EduPro.Tests.Invoices.DeservedFeeTest.addDeservedFee` | ناجح |  |
| `EduPro.Tests.Invoices.DeservedFeeTest.deleteDeservedFee` | ناجح |  |
| `EduPro.Tests.Invoices.DeservedFeeTest.editDeservedFee` | ناجح |  |
| `EduPro.Tests.Invoices.ReturnInvoiceTest.addReturnInvoice` | ناجح |  |
| `EduPro.Tests.Invoices.ReturnInvoiceTest.deleteReturnInvoice` | ناجح |  |
| `EduPro.Tests.Invoices.ReturnInvoiceTest.editReturnInvoice` | ناجح |  |
| `EduPro.Tests.Invoices.SalesInvoiceTest.addSalesInvoice` | ناجح |  |
| `EduPro.Tests.Invoices.SalesInvoiceTest.deleteSalesInvoice` | ناجح |  |
| `EduPro.Tests.Invoices.SalesInvoiceTest.editSalesInvoice` | ناجح |  |
| `EduPro.Tests.Items.ItemCategoryTest.addItemCategory` | ناجح |  |
| `EduPro.Tests.Items.ItemCategoryTest.deleteItemCategory` | ناجح |  |
| `EduPro.Tests.Items.ItemCategoryTest.editItemCategory` | ناجح |  |
| `EduPro.Tests.Items.ItemTest.addItem` | ناجح |  |
| `EduPro.Tests.Items.ItemTest.deleteItem` | ناجح |  |
| `EduPro.Tests.Items.ItemTest.editItem` | ناجح |  |
| `EduPro.Tests.Items.UnitTest.addUnit` | ناجح |  |
| `EduPro.Tests.Items.UnitTest.deleteUnit` | ناجح |  |
| `EduPro.Tests.Items.UnitTest.editUnit` | ناجح |  |
| `EduPro.Tests.SchoolData.ClassroomTest.addClassroom` | ناجح |  |
| `EduPro.Tests.SchoolData.ClassroomTest.deleteClassroom` | ناجح |  |
| `EduPro.Tests.SchoolData.ClassroomTest.editClassroom` | ناجح |  |
| `EduPro.Tests.SchoolData.GuardianTest.addGuardian` | ناجح |  |
| `EduPro.Tests.SchoolData.GuardianTest.deleteGuardian` | ناجح |  |
| `EduPro.Tests.SchoolData.GuardianTest.editGuardian` | ناجح |  |
| `EduPro.Tests.SchoolData.NationalityTest.addNationality` | ناجح |  |
| `EduPro.Tests.SchoolData.NationalityTest.deleteNationality` | ناجح |  |
| `EduPro.Tests.SchoolData.NationalityTest.editNationality` | ناجح |  |
| `EduPro.Tests.SchoolData.RowTest.addRow` | ناجح |  |
| `EduPro.Tests.SchoolData.RowTest.deleteRow` | ناجح |  |
| `EduPro.Tests.SchoolData.RowTest.editRow` | ناجح |  |
| `EduPro.Tests.SchoolData.ServiceCategoryTest.addServiceCategory` | ناجح |  |
| `EduPro.Tests.SchoolData.ServiceCategoryTest.deleteServiceCategory` | ناجح |  |
| `EduPro.Tests.SchoolData.ServiceCategoryTest.editServiceCategory` | ناجح |  |
| `EduPro.Tests.SchoolData.ServiceTest.addService` | ناجح |  |
| `EduPro.Tests.SchoolData.ServiceTest.deleteService` | ناجح |  |
| `EduPro.Tests.SchoolData.ServiceTest.editService` | ناجح |  |
| `EduPro.Tests.SchoolData.StageTest.addStage` | ناجح |  |
| `EduPro.Tests.SchoolData.StageTest.deleteStage` | ناجح |  |
| `EduPro.Tests.SchoolData.StageTest.editStage` | ناجح |  |
| `EduPro.Tests.SchoolData.StudentStatusTest.addStudentStatus` | ناجح |  |
| `EduPro.Tests.SchoolData.StudentStatusTest.deleteStudentStatus` | ناجح |  |
| `EduPro.Tests.SchoolData.StudentStatusTest.editStudentStatus` | ناجح |  |
| `EduPro.Tests.SchoolData.StudentTest.addStudent` | ناجح |  |
| `EduPro.Tests.SchoolData.StudentTest.deleteStudent` | ناجح |  |
| `EduPro.Tests.SchoolData.StudentTest.editStudent` | ناجح |  |
| `EduPro.Tests.SessionContextTest.selectedBranchAndLatestYearPersistAfterReload` | ناجح |  |

الحدود المعروفة موضحة في `APP_OBSERVATIONS_AR.md`. إعادة تشغيل الحالة لاحقًا لا تغير أدلة التشغيل الأصلي؛ احتفظ بمجلد كل تشغيل للمراجعة.
