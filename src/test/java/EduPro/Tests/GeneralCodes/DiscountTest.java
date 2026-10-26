package EduPro.Tests.GeneralCodes;

import EduPro.System_Modules.GeneralCodes.DiscountPage;
import TestSupport.MasterScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("أنواع الخصومات")
public class DiscountTest extends MasterScenarioTest {
  @Test(groups = "ui", description = "أنواع الخصومات — إضافة سجل مستقل والتحقق من حفظه")
  public void addDiscount() {
    addAndVerify(new DiscountPage(driver, settings), "Discount", "Discounts");
  }

  @Test(
      groups = "ui",
      description = "أنواع الخصومات — تعديل سجل مجهز للحالة والتحقق بعد إعادة الفتح")
  public void editDiscount() {
    editAndVerify(new DiscountPage(driver, settings), "Discount", "Discounts");
  }

  @Test(groups = "ui", description = "أنواع الخصومات — حذف سجل مجهز للحالة والتحقق من غيابه")
  public void deleteDiscount() {
    deleteAndVerify(new DiscountPage(driver, settings), "Discount", "Discounts");
  }

  @Test(
      groups = {"ui", "sheet-expansion", "GC03-005"},
      description = "GC03-005 — إلغاء إدخال أنواع الخصومات قبل الحفظ")
  public void cancelAddDiscount() {
    cancelAddAndVerify(new DiscountPage(driver, settings), "Discount", "Discounts");
  }

  @Test(
      groups = {"ui", "sheet-expansion", "GC03-015"},
      description = "GC03-015 — حفظ الاسم العربي والإنجليزي بشكل مستقل")
  public void preserveBilingualDiscount() {
    preserveBilingualAndVerify(new DiscountPage(driver, settings), "Discount", "Discounts");
  }
}
