package EduPro.System_Modules;

import EduPro.Bots.ElementActions;
import EduPro.Components.*;
import EduPro.Models.DocumentData;
import EduPro.Utilities.Settings;
import io.qameta.allure.Step;
import org.openqa.selenium.*;

public abstract class DocumentPage {
  protected final WebDriver driver;
  protected final Settings settings;
  protected final ElementActions actions;
  protected final FormFields fields;
  private final Feedback feedback;
  private final String listRoute, newRoute, editRoute;

  protected DocumentPage(
      WebDriver driver, Settings settings, String listRoute, String newRoute, String editRoute) {
    this.driver = driver;
    this.settings = settings;
    this.listRoute = listRoute;
    this.newRoute = newRoute;
    this.editRoute = editRoute;
    actions = new ElementActions(driver, settings);
    fields = new FormFields(driver, settings);
    feedback = new Feedback(driver, settings);
  }

  private void navigate(String route) {
    String url = settings.baseUrl() + "/#/" + route;
    if (!driver.getCurrentUrl().equals(url)) driver.get(url);
    driver.navigate().refresh();
    actions.waits.visibleElement(By.cssSelector("nav .content-header-title"));
    actions.waits.settled();
  }

  @Step("فتح نموذج مستند جديد")
  public void openNew() {
    navigate(newRoute);
    awaitForm();
  }

  @Step("فتح المستند المحدد للتعديل من قائمته")
  public void openEdit(int id, String identity) {
    navigate(listRoute);
    actions.waits.visibleElement(By.cssSelector("table tbody"));
    String row =
        "//tbody/tr[.//*[@id='invoice-row-"
            + id
            + "-preview-icon'] or td[contains(normalize-space(.),"
            + ElementActions.xpathLiteral(identity)
            + ")]]";
    By edit =
        By.xpath(row + "//*[name()='svg' and contains(@class,'feather-edit')]/ancestor::button[1]");
    String expected = editRoute.replace("{id}", Integer.toString(id));
    var repeat = new EduPro.Bots.RepeatAction(java.time.Duration.ofSeconds(2));
    actions.waits.until.until(
        d -> {
          if (d.getCurrentUrl().contains(expected)) return true;
          repeat.run(
              () -> {
                actions.click(edit);
              });
          return false;
        });
    awaitForm();
  }

  private void awaitForm() {
    actions.waits.until.until(
        d ->
            !d.findElements(
                    By.cssSelector(
                        ".content-body textarea,.content-body button[data-action-type='save']"))
                .isEmpty());
  }

  @Step("إدخال بيانات المستند")
  public void fill(DocumentData data) {
    if (data.student() != null) selectStudent(data.student());
    data.dates().forEach(fields::date);
    data.choices().forEach(fields::select);
    data.fields().forEach(fields::type);
    if (actions.waits.visible(By.cssSelector("textarea"))) notes(data.notes());
  }

  public void selectStudent(String ownedName) {
    new StudentLookup(driver, settings).choose(ownedName);
  }

  public void notes(String value) {
    By notes = By.cssSelector("textarea");
    actions.type(notes, value);
    actions.waits.visibleElement(notes).sendKeys(Keys.TAB);
  }

  public String readNotes() {
    return actions.value(By.cssSelector("textarea"));
  }

  public void waitForNotes(String expected) {
    actions.waits.until.until(d -> readNotes().equals(expected));
  }

  public String value(String field) {
    return field.equals("notes") ? readNotes() : fields.read(field);
  }

  public void value(String field, String value) {
    if (field.equals("notes")) notes(value);
    else fields.type(field, value);
  }

  public void waitForValue(String field, String expected) {
    actions.waits.until.until(d -> value(field).equals(expected));
  }

  @Step("حفظ المستند من الواجهة")
  public void save() {
    feedback.performAndAwaitSuccess(
        () -> actions.click(By.cssSelector("button[data-action-type='save']")));
  }

  @Step("الرجوع إلى قائمة المستندات دون حفظ التغييرات")
  public void discardChanges() {
    // Keep the same document so the observer can see writes triggered by route leave hooks.
    driver.navigate().to(settings.baseUrl() + "/#/" + listRoute);
    actions.waits.visibleElement(By.cssSelector("table tbody"));
    actions.waits.settled();
  }

  @Step("حذف المستند المحدد من قائمته")
  public void delete(int id, String code, String identity) {
    requestDelete(id, code, identity);
    feedback.confirmDelete();
  }

  @Step("إلغاء تأكيد حذف المستند المحدد")
  public void cancelDelete(int id, String code, String identity) {
    requestDelete(id, code, identity);
    feedback.cancelDelete();
  }

  @Step("فتح تأكيد حذف المستند المحدد من قائمته")
  private void requestDelete(int id, String code, String identity) {
    navigate(listRoute);
    actions.waits.until.until(
        d -> !actions.waits.visible(By.cssSelector("textarea#textarea,textarea#notes")));
    actions.waits.visibleElement(By.cssSelector("table tbody"));
    String row =
        "//tbody/tr[.//*[@id='invoice-row-"
            + id
            + "-delete-icon'] or td[contains(normalize-space(.),"
            + ElementActions.xpathLiteral(identity)
            + ")]]";
    try {
      new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(5))
          .until(d -> !d.findElements(By.xpath(row)).isEmpty());
    } catch (TimeoutException notOnInitialPage) {
      /* Use the screen's server-side filter below. */
    }
    By target = By.xpath(row + "//button[@data-action-type='delete']");
    if (driver.findElements(target).isEmpty() && !driver.findElements(By.xpath(row)).isEmpty())
      target = By.xpath(row + "//*[name()='svg' and contains(@class,'feather-trash')]");
    if (driver.findElements(target).isEmpty()) {
      By toggle = By.cssSelector("button.btn-filter");
      if (actions.waits.visible(toggle)
          && !actions.waits.visible(By.cssSelector("input#transactionNumber,input#code")))
        actions.click(toggle);
      By search = By.cssSelector("input#transactionNumber,input#code,input[placeholder*='بحث']");
      actions.type(search, code);
      actions.waits.visibleElement(search).sendKeys(Keys.ENTER);
      actions.waits.settled();
    }
    actions.click(target);
  }
}
