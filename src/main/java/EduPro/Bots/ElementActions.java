package EduPro.Bots;

import EduPro.Utilities.Settings;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;

public class ElementActions {
    private final WebDriver driver;
    public final WaitActions waits;
    public ElementActions(WebDriver driver, Settings settings) {
        this.driver=driver; waits=new WaitActions(driver,settings);
    }
    public void click(By by) {
        waits.settled();
        waits.until.until(d -> {
            WebElement element=waits.visibleElement(by);
            if (!element.isEnabled()) return false;
            try { element.click(); return true; }
            catch (ElementClickInterceptedException | StaleElementReferenceException e) { return false; }
        });
    }
    public void type(By by, String value) {
        WebElement element=waits.visibleElement(by);
        element.sendKeys(Keys.chord(Keys.CONTROL,"a"), value == null ? "" : value, Keys.TAB);
    }
    public String value(By by) { return waits.visibleElement(by).getDomProperty("value"); }
    public static String xpathLiteral(String text) {
        if (!text.contains("'")) return "'"+text+"'";
        if (!text.contains("\"")) return "\""+text+"\"";
        return "concat('"+text.replace("'","',\"'\",'")+"')";
    }
}
