package EduPro.Components;

import EduPro.Bots.ElementActions;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class RecordList {
    private final WebDriver driver;
    private final ElementActions actions;
    public RecordList(WebDriver driver,Settings settings) {this.driver=driver; actions=new ElementActions(driver,settings);}
    public void search(String text) {
        if(!driver.findElements(row(text)).isEmpty())return;
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver,java.time.Duration.ofSeconds(3))
                    .until(d -> !d.findElements(row(text)).isEmpty());
            return;
        } catch(TimeoutException notOnInitialPage) { /* Search if the owned record is outside the loaded page. */ }
        By search=By.cssSelector(".content-body input[placeholder*='بحث'],.content-body input[placeholder*='Search']");
        boolean server=false;
        if(!actions.waits.visible(search)) {
            By filter=By.cssSelector("button.btn-filter");
            if(actions.waits.visible(filter) && !actions.waits.visible(By.cssSelector("input#studentName,input#employeeName,input#arabicName"))) actions.click(filter);
            search=By.cssSelector("input#studentName,input#employeeName,input#arabicName");server=true;
        }
        actions.type(search,text); actions.waits.settled();
        if(server) {actions.waits.visibleElement(search).sendKeys(Keys.ENTER);actions.waits.settled();}
    }
    private String identity(String text) {return "td[normalize-space(.)="+ElementActions.xpathLiteral(text)+" or starts-with(normalize-space(.),"+ElementActions.xpathLiteral(text+" - ")+")]";}
    private By row(String text) {return By.xpath("//tbody/tr["+identity(text)+"]");}
    public boolean containsExact(String text) { return !driver.findElements(row(text)).isEmpty(); }
    public boolean waitForExact(String text) {search(text);actions.waits.visibleElement(row(text));return true;}
    public void editExact(String text) {
        search(text);
        actions.click(By.xpath("//tbody/tr["+identity(text)+"]//button[@data-action-type='edit']"));
    }
    public void deleteExact(String text) {
        search(text);
        actions.click(By.xpath("//tbody/tr["+identity(text)+"]//button[@data-action-type='delete']"));
    }
}
