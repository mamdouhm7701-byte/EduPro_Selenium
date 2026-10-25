package EduPro.System_Modules;

import EduPro.Bots.ElementActions;
import EduPro.Components.*;
import EduPro.Models.MasterData;
import EduPro.Utilities.Settings;
import io.qameta.allure.Step;
import org.openqa.selenium.*;

public abstract class MasterPage {
    protected final WebDriver driver;
    protected final Settings settings;
    protected final ElementActions actions;
    protected final FormFields fields;
    protected final RecordList records;
    private final Feedback feedback;
    private final String route;
    protected MasterPage(WebDriver driver, Settings settings,String route) {
        this.driver=driver; this.settings=settings;this.route=route;
        actions=new ElementActions(driver,settings); fields=new FormFields(driver,settings);
        records=new RecordList(driver,settings); feedback=new Feedback(driver,settings);
    }
    @Step("فتح شاشة البيانات") public void open() {
        String url=settings.baseUrl()+"/#/"+route;
        if(!driver.getCurrentUrl().equals(url)) driver.get(url);
        driver.navigate().refresh();
        actions.waits.visibleElement(By.xpath("//button[@data-action-type='new'][normalize-space()='إضافة']"));
        actions.waits.visibleElement(By.cssSelector("table tbody"));
        actions.waits.settled();
    }
    @Step("فتح نموذج الإضافة") public void beginAdd() {
        By create=By.xpath("//button[@data-action-type='new'][normalize-space()='إضافة']");
        By form=By.cssSelector("[role='dialog'] input#arabicName,[role='dialog'] input[name='arabicName']");
        long[] lastClick={0};
        actions.waits.until.until(d -> {
            if(actions.waits.visible(form))return true;
            if(System.nanoTime()-lastClick[0]>java.time.Duration.ofSeconds(2).toNanos()) {
                try {
                    var buttons=d.findElements(create).stream().filter(WebElement::isDisplayed).filter(WebElement::isEnabled).toList();
                    if(!buttons.isEmpty()) {buttons.getFirst().click();lastClick[0]=System.nanoTime();}
                } catch(StaleElementReferenceException | ElementClickInterceptedException rendering) {return false;}
            }
            return false;
        });
        awaitForm();
    }
    protected void awaitForm() {
        actions.waits.visibleElement(By.cssSelector("[role='dialog'] input#arabicName,[role='dialog'] input[name='arabicName']"));
        actions.waits.until.until(d -> (Boolean)((JavascriptExecutor)d).executeScript("return !Array.from(document.querySelectorAll('[role=dialog]')).some(e=>e.getAnimations({subtree:true}).some(a=>a.playState==='running'))"));
    }
    @Step("إدخال بيانات النموذج") public void fill(MasterData data) {
        data.fields().forEach(fields::type);
        data.choices().forEach(fields::select);
    }
    @Step("حفظ النموذج والتحقق من رسالة النجاح") public void save() {
        actions.click(By.cssSelector("button[data-action-type='save']")); feedback.awaitSuccess();
    }
    @Step("إضافة سجل من الواجهة") public void add(MasterData data) { beginAdd(); fill(data); save(); }
    @Step("تعديل السجل المحدد من الواجهة") public void editExact(String name, MasterData data) {
        records.editExact(name);awaitForm();
        actions.waits.until.until(d -> fields.read("arabicName").equals(name));
        fill(data);save();
    }
    @Step("حذف السجل المحدد من الواجهة") public void deleteExact(String name) {records.deleteExact(name);feedback.confirmDelete();}
    public boolean containsExact(String name) {return records.containsExact(name);}
    public boolean waitForExact(String name) {return records.waitForExact(name);}
    public void closeWithoutSaving() { actions.click(By.xpath("//button[normalize-space()='إغلاق']")); }
}
