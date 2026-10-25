package EduPro.System_Modules.Items;
import EduPro.System_Modules.EntityPage;
import EduPro.Utilities.Settings;
import EduPro.Models.MasterData;
import EduPro.Bots.ElementActions;
import org.openqa.selenium.*;
public class ItemPage extends EntityPage {
    public ItemPage(WebDriver driver,Settings settings) {super(driver,settings,"Items/");}
    @Override public void fill(MasterData data) {
        super.fill(data);
        String store=data.choices().get("store");
        if(store!=null) {
            By row=By.xpath("//table//td[normalize-space(.)="+ElementActions.xpathLiteral(store)+"]");
            if(!actions.waits.visible(row)) {
                actions.click(By.xpath("//button[normalize-space()='إضافة مخزن']"));actions.waits.visibleElement(row);
            }
        }
    }
}
