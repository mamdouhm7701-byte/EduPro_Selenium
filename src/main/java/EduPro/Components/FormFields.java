package EduPro.Components;

import EduPro.Bots.ElementActions;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class FormFields {
    private final WebDriver driver;
    private final ElementActions actions;
    public FormFields(WebDriver driver, Settings settings) { this.driver=driver; actions=new ElementActions(driver,settings); }
    private By input(String name) {
        String literal=ElementActions.xpathLiteral(name);
        return By.xpath("//*[self::input or self::textarea][@name="+literal+" or @id="+literal+"]");
    }
    public void type(String name,String value) { actions.type(input(name),value); }
    public String read(String name) { return actions.value(input(name)); }
    public void select(String name,String exactText) {
        String literal=ElementActions.xpathLiteral(name);
        By control=By.xpath("//div[contains(concat(' ',@class,' '),' v-select ')][@name="+literal+" or @label-text="+literal+"]//input[@role='combobox'] | //div[contains(concat(' ',@class,' '),' v-select ')][@name="+literal+" or @label-text="+literal+"]//input[contains(@class,'vs__search')]");
        actions.click(control);
        WebElement input=actions.waits.visibleElement(control);
        input.sendKeys(exactText);
        By option=By.xpath("//li[@role='option'][normalize-space(.)="+ElementActions.xpathLiteral(exactText)+"]");
        actions.click(option);
        input.sendKeys(Keys.TAB);
    }
}
