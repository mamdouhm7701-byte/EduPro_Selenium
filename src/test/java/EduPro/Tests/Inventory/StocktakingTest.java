package EduPro.Tests.Inventory;

import EduPro.System_Modules.Inventory.StocktakingPage;
import TestSupport.DocumentScenarioTest;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("محضر الجرد")
public class StocktakingTest extends DocumentScenarioTest {
  @Test(groups = "ui", description = "محضر الجرد — إضافة مستند مستقل من الواجهة")
  public void addStocktaking() {
    addAndVerify(
        new StocktakingPage(driver, settings), "Stocktaking", "ItemTransactions/stocktaking");
  }

  @Test(groups = "ui", description = "محضر الجرد — تعديل مستند مجهز للحالة والتحقق من حفظ التعديل")
  public void editStocktaking() {
    editAndVerify(
        new StocktakingPage(driver, settings), "Stocktaking", "ItemTransactions/stocktaking");
  }

  @Test(groups = "ui", description = "محضر الجرد — حذف مستند مجهز للحالة والتحقق من غيابه")
  public void deleteStocktaking() {
    deleteAndVerify(
        new StocktakingPage(driver, settings), "Stocktaking", "ItemTransactions/stocktaking");
  }
}
