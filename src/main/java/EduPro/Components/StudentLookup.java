package EduPro.Components;
import EduPro.Bots.ElementActions;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;
public class StudentLookup {
    private final ElementActions actions;
    public StudentLookup(WebDriver driver,Settings settings) {actions=new ElementActions(driver,settings);}
    public void choose(String ownedName) {
        actions.type(By.id("autosuggest__input_ajax"),ownedName);
        actions.click(By.xpath("//li[contains(@class,'autosuggest__results-item')][contains(normalize-space(.),"+ElementActions.xpathLiteral(ownedName)+")]"));
        actions.waits.settled();
    }
}
