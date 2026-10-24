package EduPro.System_Modules.Login;

import EduPro.Bots.ElementActions;
import EduPro.Models.WorkContext;
import EduPro.Utilities.FiscalPeriods;
import EduPro.Utilities.Settings;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Step;
import java.time.LocalDate;
import java.util.List;
import org.openqa.selenium.*;

public class SessionContextPage {
    private final WebDriver driver;
    private final ElementActions actions;
    public SessionContextPage(WebDriver driver, Settings settings) {
        this.driver=driver; actions=new ElementActions(driver,settings);
    }
    private WebElement dropdown(boolean years) {
        actions.waits.visibleElement(By.cssSelector("nav li.dropdown-language"));
        return actions.waits.until.until(d -> d.findElements(By.cssSelector("nav li.dropdown-language")).stream()
                .filter(e -> e.findElements(By.cssSelector(".dropdown-item")).stream()
                        .anyMatch(i -> i.getDomProperty("textContent").trim().equals("الكل")) == years)
                .filter(e -> years || e.findElements(By.cssSelector("img[alt]")).isEmpty())
                .findFirst().orElse(null));
    }
    private List<String> periodLabels() {
        return dropdown(true).findElements(By.cssSelector(".dropdown-item")).stream()
                .map(e -> e.getDomProperty("textContent").trim()).toList();
    }
    private void choose(boolean years,String value) {
        actions.waits.until.until(d -> !actions.waits.visible(By.cssSelector(".Vue-Toastification__toast")));
        WebElement menu=dropdown(years);
        menu.findElement(By.cssSelector("a.dropdown-toggle")).click();
        actions.waits.until.until(d -> menu.findElements(By.cssSelector(".dropdown-item")).stream()
                .filter(WebElement::isDisplayed).filter(e -> e.getText().trim().equals(value)).findFirst().map(e -> {e.click();return true;}).orElse(false));
        actions.waits.settled();
    }
    @Step("اختيار الفرع وأحدث سنة مالية متاحة")
    public WorkContext prepare(String branch) {
        choose(false,branch);
        choose(true,FiscalPeriods.latest(periodLabels()));
        return readAndVerifyLatest(branch);
    }
    @Step("التحقق من استمرار الفرع وأحدث سنة بعد تحديث الصفحة")
    public WorkContext readAndVerifyLatest(String branch) {
        driver.navigate().refresh();
        actions.waits.visibleElement(By.cssSelector("nav li.dropdown-language"));
        actions.waits.settled();
        String latest=FiscalPeriods.latest(periodLabels());
        actions.waits.until.until(d -> dropdown(false).findElement(By.cssSelector("a.dropdown-toggle")).getText().trim().equals(branch)
                && dropdown(true).findElement(By.cssSelector("a.dropdown-toggle")).getText().trim().equals(latest));
        try {
            JavascriptExecutor js=(JavascriptExecutor)driver;
            int branchId=Integer.parseInt((String)js.executeScript("return localStorage.getItem('@BRANCH_ID')"));
            JsonNode year=new ObjectMapper().readTree((String)js.executeScript("return localStorage.getItem('@CURRENT_YEAR')"));
            if(branchId<=0 || !year.hasNonNull("year")) throw new IllegalStateException("Incomplete work context");
            if (!year.path("year").asText().equals(latest)) throw new IllegalStateException("Stored fiscal period differs from visible period");
            return new WorkContext(branch,branchId,latest,year.path("year").asText(),
                    LocalDate.parse(year.path("startDate").asText().substring(0,10)),
                    LocalDate.parse(year.path("endDate").asText().substring(0,10)));
        } catch(Exception e) { throw new IllegalStateException("Cannot verify branch and fiscal year; writes are disabled",e); }
    }
}
