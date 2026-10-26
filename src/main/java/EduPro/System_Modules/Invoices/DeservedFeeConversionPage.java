package EduPro.System_Modules.Invoices;

import EduPro.Bots.ElementActions;
import EduPro.Components.Feedback;
import EduPro.Utilities.Settings;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import java.math.BigDecimal;
import org.openqa.selenium.*;

public final class DeservedFeeConversionPage {
  private final WebDriver driver;
  private final Settings settings;
  private final ElementActions actions;

  public DeservedFeeConversionPage(WebDriver driver, Settings settings) {
    this.driver = driver;
    this.settings = settings;
    actions = new ElementActions(driver, settings);
  }

  private By row(String student) {
    return By.xpath(
        "//tbody/tr[td[normalize-space(.)=" + ElementActions.xpathLiteral(student) + "]]");
  }

  private void overview(String student) {
    driver.get(settings.baseUrl() + "/#/deservedFees/");
    driver.navigate().refresh();
    actions.waits.visibleElement(By.cssSelector("table tbody"));
    actions.waits.settled();
    By input = By.id("studentName");
    if (!actions.waits.visible(input)) actions.click(By.cssSelector("button.btn-filter"));
    actions.type(input, student);
    actions.waits.visibleElement(input).sendKeys(Keys.ENTER);
    actions.waits.visibleElement(row(student));
    actions.waits.settled();
  }

  private By conversion(String student) {
    return By.xpath(
        "//tbody/tr[td[normalize-space(.)="
            + ElementActions.xpathLiteral(student)
            + "]]//button[.//*[name()='svg' and contains(@class,'feather-shopping-bag')]]");
  }

  @Step("فتح تحويل الرسوم المحددة من الاستعراض")
  public void openConversion(String student) {
    overview(student);
    actions.click(conversion(student));
    actions.waits.until.until(d -> d.getCurrentUrl().contains("deservedFees/edit/"));
    actions.waits.visibleElement(priceField());
  }

  private By priceField() {
    return By.cssSelector(".service-feature input[type='number']");
  }

  @Step("فتح تحويل الرسم ذي الكود {code} للطالب {student}")
  public void openConversionForCode(String code, String student) {
    overview(student);
    String row =
        "//tbody/tr[td[normalize-space(.)="
            + ElementActions.xpathLiteral(student)
            + "] and td[normalize-space(.)="
            + ElementActions.xpathLiteral(code)
            + "]]";
    actions.click(
        By.xpath(row + "//button[.//*[name()='svg' and contains(@class,'feather-shopping-bag')]]"));
    actions.waits.visibleElement(priceField());
  }

  public void waitForPrice(String expected) {
    actions.waits.until.until(
        d -> number(actions.value(priceField())).compareTo(new BigDecimal(expected)) == 0);
  }

  @Step("إدخال قيمة التحويل {value} من الرسوم المتبقية")
  public void price(String value) {
    actions.type(priceField(), value);
    actions.waits.visibleElement(priceField()).sendKeys(Keys.TAB);
    Allure.addAttachment(
        "قيمة التحويل المدخلة والمعروضة",
        "المدخل=" + value + "؛ المعروض بعد مغادرة الحقل=" + actions.value(priceField()));
    waitForPrice(value);
  }

  @Step("تحديد علامة مستقلة لفاتورة التحويل الحالية")
  public void conversionNotes(String value) {
    new EduPro.Components.ServiceLines(driver, settings).notes(value);
  }

  @Step("تحويل الرسوم إلى فاتورة مبيعات دون طباعة أو تحصيل")
  public void convert() {
    new Feedback(driver, settings)
        .performAndAwaitSuccess(
            () ->
                actions.click(
                    By.cssSelector("button.btn-relief-primary[data-action-type='edit']")));
  }

  @Step("محاولة تحويل قيمة غير صالحة وقراءة سبب الرفض")
  public String rejectedConversion() {
    actions.click(By.cssSelector("button.btn-relief-primary[data-action-type='edit']"));
    String message =
        actions.waits.until.until(
            d -> {
              var popups = d.findElements(By.cssSelector(".swal2-popup"));
              return popups.stream()
                  .filter(WebElement::isDisplayed)
                  .map(WebElement::getText)
                  .filter(t -> !t.isBlank())
                  .findFirst()
                  .orElse(null);
            });
    if (actions.waits.visible(By.cssSelector(".swal2-icon-success")))
      throw new IllegalStateException("Invalid conversion unexpectedly succeeded: " + message);
    new Feedback(driver, settings).dismiss();
    return message;
  }

  @Step("قراءة أصل الرسوم والمحَوّل والمتبقي والحالة من الاستعراض")
  public EduPro.Models.FeeOverview readOverview(String student) {
    overview(student);
    var record = actions.waits.visibleElement(row(student));
    var cells = record.findElements(By.tagName("td"));
    Allure.addAttachment("صف استعراض الرسوم المملوك", record.getText());
    if (cells.size() < 9)
      throw new IllegalStateException("Expected amount and status columns in fee overview");
    return new EduPro.Models.FeeOverview(
        number(cells.get(5).getText()),
        number(cells.get(6).getText()),
        number(cells.get(7).getText()),
        cells.get(8).getText());
  }

  public boolean canConvert(String student) {
    return !driver.findElements(conversion(student)).isEmpty();
  }

  private static BigDecimal number(String text) {
    return new BigDecimal(text.strip().replace(",", "").replace("\u00a0", ""));
  }
}
