package EduPro.System_Modules;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;
public abstract class EntityPage extends MasterPage {
    protected EntityPage(WebDriver driver,Settings settings,String route) {super(driver,settings,route);}
    @Override public void beginAdd() {
        actions.click(By.xpath("//button[@data-action-type='new'][normalize-space()='إضافة']"));
        awaitForm();
    }
    @Override protected void awaitForm() {
        actions.waits.visibleElement(By.cssSelector("input#arabicName,input[name='arabicName']"));
        actions.waits.until.until(d -> !d.findElements(By.cssSelector("button[data-action-type='save']")).isEmpty());
        actions.waits.settled();
    }
}
