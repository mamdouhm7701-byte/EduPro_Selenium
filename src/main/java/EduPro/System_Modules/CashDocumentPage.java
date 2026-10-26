package EduPro.System_Modules;

import EduPro.Components.CashPayments;
import EduPro.Components.CheckboxFields;
import EduPro.Models.DocumentData;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public abstract class CashDocumentPage extends DocumentPage {
  protected CashDocumentPage(
      WebDriver driver, Settings settings, String list, String create, String edit) {
    super(driver, settings, list, create, edit);
  }

  @Override
  public void fill(DocumentData data) {
    super.fill(data);
    if (data.student() != null) {
      var checkboxes = new CheckboxFields(driver);
      if (!checkboxes.selectIfPresent("دفعة مقدمة"))
        checkboxes.selectIfPresent("استرداد رصيد أول المدة");
    }
    if (data.safe() != null)
      new CashPayments(driver, settings)
          .add(data.safe(), data.fields().getOrDefault("value", "10"));
  }
}
