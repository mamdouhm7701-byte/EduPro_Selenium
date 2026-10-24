package EduPro.Components;

import EduPro.Bots.ElementActions;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class RecordList {
    private final WebDriver driver;
    private final ElementActions actions;
    public RecordList(WebDriver driver,Settings settings) {this.driver=driver; actions=new ElementActions(driver,settings);}
    public void search(String text) {
        By search=By.cssSelector("input[placeholder*='بحث'],input[placeholder*='Search']");
        actions.type(search,text); actions.waits.settled();
    }
    private By row(String text) {return By.xpath("//tbody/tr[td[normalize-space(.)="+ElementActions.xpathLiteral(text)+"]]");}
    public boolean containsExact(String text) { search(text); return actions.waits.visible(row(text)); }
    public void editExact(String text) {
        search(text);
        actions.click(By.xpath("//tbody/tr[td[normalize-space(.)="+ElementActions.xpathLiteral(text)+"]]//button[@data-action-type='edit']"));
    }
    public void deleteExact(String text) {
        search(text);
        actions.click(By.xpath("//tbody/tr[td[normalize-space(.)="+ElementActions.xpathLiteral(text)+"]]//button[@data-action-type='delete']"));
    }
}
