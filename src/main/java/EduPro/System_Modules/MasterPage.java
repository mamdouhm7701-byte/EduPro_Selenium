package EduPro.System_Modules;

import EduPro.Bots.ElementActions;
import EduPro.Components.*;
import EduPro.Models.MasterData;
import EduPro.Utilities.Settings;
import io.qameta.allure.Step;
import org.openqa.selenium.*;

public abstract class MasterPage {
  protected static final By ARABIC_NAME =
      By.cssSelector("input#arabicName,input[name='arabicName']");
  protected static final By CREATE_BUTTON = By.cssSelector("button[data-action-type='new']");
  protected final WebDriver driver;
  protected final Settings settings;
  protected final ElementActions actions;
  protected final FormFields fields;
  protected final RecordList records;
  private final Feedback feedback;
  private final String route;
  protected final String formRoot;
  protected final By formName;
  protected final By saveButton;

  protected MasterPage(WebDriver driver, Settings settings, String route) {
    this(driver, settings, route, "//*[@role='dialog']");
  }

  protected MasterPage(WebDriver driver, Settings settings, String route, String formRoot) {
    this.formRoot = formRoot;
    formName = By.xpath(formRoot + "//input[@name='arabicName' or @id='arabicName']");
    saveButton = By.xpath(formRoot + "//button[@data-action-type='save']");
    this.driver = driver;
    this.settings = settings;
    this.route = route;
    actions = new ElementActions(driver, settings);
    fields = new FormFields(driver, settings, formRoot);
    records = new RecordList(driver, settings);
    feedback = new Feedback(driver, settings);
  }

  @Step("فتح شاشة البيانات")
  public void open() {
    String url = settings.baseUrl() + "/#/" + route;
    if (!driver.getCurrentUrl().equals(url)) driver.get(url);
    driver.navigate().refresh();
    actions.waits.visibleElement(CREATE_BUTTON);
    actions.waits.visibleElement(By.cssSelector("table tbody"));
    actions.waits.settled();
  }

  @Step("فتح نموذج الإضافة")
  public void beginAdd() {
    By create = CREATE_BUTTON;
    By form = formName;
    var repeat = new EduPro.Bots.RepeatAction(java.time.Duration.ofSeconds(2));
    actions.waits.until.until(
        d -> {
          if (actions.waits.visible(form)) return true;
          repeat.run(
              () -> {
                try {
                  var buttons =
                      d.findElements(create).stream()
                          .filter(WebElement::isDisplayed)
                          .filter(WebElement::isEnabled)
                          .toList();
                  if (!buttons.isEmpty()) {
                    buttons.getFirst().click();
                  }
                } catch (StaleElementReferenceException
                    | ElementClickInterceptedException rendering) {
                  // Next poll retries navigation after rendering settles.
                }
              });
          return false;
        });
    awaitForm();
    io.qameta.allure.Allure.addAttachment(
        "Form selector scope",
        "root="
            + formRoot
            + "; visible scoped arabicName="
            + driver.findElements(formName).stream().filter(WebElement::isDisplayed).count()
            + "; visible global arabicName="
            + driver.findElements(ARABIC_NAME).stream().filter(WebElement::isDisplayed).count());
  }

  protected void awaitForm() {
    actions.waits.visibleElement(formName);
    actions.waits.until.until(
        d ->
            (Boolean)
                ((JavascriptExecutor) d)
                    .executeScript(
                        "return !Array.from(document.querySelectorAll('[role=dialog]')).some(e=>e.getAnimations({subtree:true}).some(a=>a.playState==='running'))"));
  }

  @Step("إدخال بيانات النموذج")
  public void fill(MasterData data) {
    data.fields().forEach(fields::type);
    data.choices().forEach(fields::select);
  }

  public String fieldValue(String field) {
    return fields.read(field);
  }

  public void fieldValue(String field, String value) {
    fields.type(field, value);
    fields.blur(field);
  }

  @Step("حفظ النموذج والتحقق من رسالة النجاح")
  public void save() {
    feedback.performAndAwaitSuccess(() -> actions.click(saveButton));
  }

  @Step("إضافة سجل من الواجهة")
  public void add(MasterData data) {
    beginAdd();
    fill(data);
    save();
  }

  @Step("تعديل السجل المحدد من الواجهة")
  public void editExact(String name, MasterData data) {
    beginEdit(name);
    fill(data);
    save();
  }

  @Step("فتح السجل المحدد للتعديل")
  public void beginEdit(String name) {
    records.search(name);
    var repeat = new EduPro.Bots.RepeatAction(java.time.Duration.ofSeconds(2));
    actions.waits.until.until(
        d -> {
          if (actions.waits.visible(formName) && actions.waits.visible(saveButton)) return true;
          if (records.containsExact(name)) {
            repeat.run(() -> records.editExact(name));
          }
          return false;
        });
    awaitForm();
    actions.waits.until.until(d -> fields.read("arabicName").equals(name));
  }

  @Step("طلب حذف السجل ثم إلغاء التأكيد")
  public void cancelDelete(String name) {
    records.deleteExact(name);
    feedback.cancelDelete();
  }

  @Step("البحث عن قيمة غير موجودة")
  public void searchAndExpectEmpty(String text) {
    records.applySearch(text);
    records.expectEmpty();
  }

  @Step("مسح البحث واستعادة القائمة")
  public void resetSearch() {
    records.applySearch("");
  }

  @Step("تطبيق فلتر الاسم دون اختصار البحث")
  public void filterName(String value) {
    records.applySearch(value);
  }

  public void awaitNameVisibility(String present, String absent) {
    actions.waits.until.until(
        d -> records.containsExact(present) && !records.containsExact(absent));
  }

  public void awaitNamesVisible(java.util.Set<String> names) {
    actions.waits.until.until(d -> names.stream().allMatch(records::containsExact));
  }

  public void awaitNoResults() {
    records.expectEmpty();
  }

  public long filteredRecordCount() {
    return records.visibleRecordCount();
  }

  @Step("محاولة حفظ بيانات غير صحيحة للتحقق من رسالة الرفض")
  public void submitForValidation() {
    actions.click(saveButton);
  }

  public java.util.List<String> validationMessages() {
    return validationMessages(null);
  }

  public java.util.List<String> validationMessages(String field) {
    long[] invalidSince = {0};
    return actions.waits.until.until(
        d -> {
          var messages =
              d
                  .findElements(
                      By.cssSelector(".text-danger,.invalid-feedback,.swal2-popup,.tooltip-inner"))
                  .stream()
                  .filter(WebElement::isDisplayed)
                  .map(WebElement::getText)
                  .map(String::strip)
                  .filter(s -> !s.isBlank())
                  .toList();
          if (!messages.isEmpty()) return messages;
          var nativeMessages =
              d.findElements(By.cssSelector("input:invalid")).stream()
                  .filter(WebElement::isDisplayed)
                  .map(e -> e.getDomProperty("validationMessage"))
                  .filter(s -> s != null && !s.isBlank())
                  .toList();
          if (!nativeMessages.isEmpty()) return nativeMessages;
          var invalid =
              d.findElements(By.cssSelector("input.is-invalid,[aria-invalid='true']")).stream()
                  .filter(WebElement::isDisplayed)
                  .findFirst();
          if (invalid.isPresent() && (field == null || hasInvalidField(field))) {
            new org.openqa.selenium.interactions.Actions(d).moveToElement(invalid.get()).perform();
            if (invalidSince[0] == 0) invalidSince[0] = System.nanoTime();
            // A stable invalid field is an accepted validation indicator, even without message
            // text.
            if (System.nanoTime() - invalidSince[0] >= java.time.Duration.ofSeconds(1).toNanos())
              return java.util.List.of();
          } else invalidSince[0] = 0;
          return null;
        });
  }

  public boolean hasInvalidField(String field) {
    String name = ElementActions.xpathLiteral(field);
    return driver
        .findElements(
            By.xpath(
                formRoot
                    + "//*[self::input or self::textarea][@name="
                    + name
                    + " or @id="
                    + name
                    + "]"))
        .stream()
        .filter(WebElement::isDisplayed)
        .anyMatch(
            element ->
                Boolean.TRUE.equals(
                    ((JavascriptExecutor) driver)
                        .executeScript(
                            "return arguments[0].matches('.is-invalid,[aria-invalid=true]') || !!arguments[0].closest('.is-invalid')",
                            element)));
  }

  @Step("حذف السجل المحدد من الواجهة")
  public void deleteExact(String name) {
    records.deleteExact(name);
    feedback.confirmDelete();
  }

  public boolean containsExact(String name) {
    return records.containsExact(name);
  }

  public boolean waitForExact(String name) {
    return records.waitForExact(name);
  }

  public void closeWithoutSaving() {
    actions.click(By.xpath("//button[normalize-space()='إغلاق']"));
  }
}
