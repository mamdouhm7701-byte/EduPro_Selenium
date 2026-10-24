package EduPro.Tests;

import EduPro.Drivers.WebDriverFactory;
import EduPro.Models.WorkContext;
import EduPro.System_Modules.Login.LoginPage;
import EduPro.System_Modules.Login.SessionContextPage;
import EduPro.Utilities.Settings;
import io.qameta.allure.Allure;
import io.qameta.allure.testng.AllureTestNg;
import java.io.ByteArrayInputStream;
import org.openqa.selenium.*;
import org.testng.ITestResult;
import org.testng.annotations.*;

@Listeners(AllureTestNg.class)
public abstract class BaseTest {
    protected WebDriver driver;
    protected Settings settings;
    protected WorkContext context;
    @BeforeClass(alwaysRun=true)
    public void openSession() {
        settings=Settings.load(); settings.requireCredentials();
        driver=WebDriverFactory.create(settings);
        try {
            new LoginPage(driver,settings).login(settings.username(),settings.password());
            context=new SessionContextPage(driver,settings).prepare(settings.branch());
            Allure.addAttachment("سياق العمل",context.toString());
        } catch(RuntimeException | AssertionError e) {
            captureFailure(); driver.quit(); driver=null; throw e;
        }
    }
    @AfterMethod(alwaysRun=true)
    public void recordFailure(ITestResult result) { if(!result.isSuccess()) captureFailure(); }
    private void captureFailure() {
        if(driver instanceof TakesScreenshot shot)
            Allure.addAttachment("صورة الفشل","image/png",new ByteArrayInputStream(shot.getScreenshotAs(OutputType.BYTES)),"png");
    }
    @AfterClass(alwaysRun=true)
    public void closeSession() { if(driver!=null) { driver.quit(); driver=null; } }
}
