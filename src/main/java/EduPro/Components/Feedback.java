package EduPro.Components;

import EduPro.Bots.ElementActions;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

public class Feedback {
    private final WebDriver driver;
    private final ElementActions actions;
    public Feedback(WebDriver driver,Settings settings) {this.driver=driver; actions=new ElementActions(driver,settings);}
    public void awaitSuccess() {
        actions.waits.until.until(d -> {
            if(actions.waits.visible(By.cssSelector(".swal2-icon-error")))
                throw new IllegalStateException("Application rejected save: "+d.findElement(By.cssSelector(".swal2-popup")).getText());
            return actions.waits.visible(By.cssSelector(".swal2-icon-success"));
        });
        dismiss(); actions.waits.settled();
    }
    public void confirmDelete() { actions.click(By.cssSelector(".swal2-confirm")); awaitSuccess(); }
    public void dismiss() {
        if(actions.waits.visible(By.cssSelector(".swal2-confirm"))) actions.click(By.cssSelector(".swal2-confirm"));
        actions.waits.until.until(d -> !actions.waits.visible(By.cssSelector(".swal2-container")));
    }
}
