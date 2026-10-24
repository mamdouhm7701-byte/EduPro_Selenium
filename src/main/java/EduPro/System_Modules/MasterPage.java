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
        if(driver.getCurrentUrl().equals(url)) driver.navigate().refresh(); else driver.get(url);
        actions.waits.visibleElement(By.cssSelector("button[data-action-type='new']"));
        actions.waits.settled();
    }
    @Step("فتح نموذج الإضافة") public void beginAdd() {
        actions.click(By.cssSelector("button[data-action-type='new']"));
        actions.waits.visibleElement(By.cssSelector("#sidebar-edit input#arabicName, #sidebar-edit input[name='arabicName']"));
        actions.waits.until.until(d -> (Boolean)((JavascriptExecutor)d).executeScript("return !document.querySelector('#sidebar-edit').getAnimations({subtree:true}).some(a=>a.playState==='running')"));
    }
    @Step("إدخال بيانات النموذج") public void fill(MasterData data) {
        data.fields().forEach(fields::type);
        data.choices().forEach(fields::select);
    }
    @Step("حفظ النموذج والتحقق من رسالة النجاح") public void save() {
        actions.click(By.cssSelector("button[data-action-type='save']")); feedback.awaitSuccess();
    }
    @Step("إضافة سجل من الواجهة") public void add(MasterData data) { beginAdd(); fill(data); save(); }
    @Step("تعديل السجل المحدد من الواجهة") public void editExact(String name, MasterData data) {records.editExact(name);fill(data);save();}
    @Step("حذف السجل المحدد من الواجهة") public void deleteExact(String name) {records.deleteExact(name);feedback.confirmDelete();}
    public boolean containsExact(String name) {return records.containsExact(name);}
    public void closeWithoutSaving() { actions.click(By.xpath("//button[normalize-space()='إغلاق']")); }
}
