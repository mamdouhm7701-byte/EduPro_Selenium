package EduPro.Tests.Stores;

import EduPro.System_Modules.Stores.ExchangeOrderPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("إذن صرف")
public class ExchangeOrderTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "إذن صرف — إضافة مستند مستقل من الواجهة")
  public void addExchangeOrder() {
    addAndVerify(
        new ExchangeOrderPage(driver, settings), "ExchangeOrder", "ItemTransactions/exchangeOrder");
  }

  @Test(groups = "ui", description = "إذن صرف — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editExchangeOrder() {
    editAndVerify(
        new ExchangeOrderPage(driver, settings), "ExchangeOrder", "ItemTransactions/exchangeOrder");
  }

  @Test(groups = "ui", description = "إذن صرف — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteExchangeOrder() {
    deleteAndVerify(
        new ExchangeOrderPage(driver, settings), "ExchangeOrder", "ItemTransactions/exchangeOrder");
  }
}
