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

@Listeners({AllureTestNg.class,TestSupport.CaseDocumentationListener.class})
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
            try {captureFailure();}catch(RuntimeException diagnostic) {e.addSuppressed(diagnostic);}
            finally {try {driver.quit();}catch(RuntimeException closing) {e.addSuppressed(closing);}finally {driver=null;}}
            throw e;
        }
    }
    @AfterMethod(alwaysRun=true)
    public void recordFailure(ITestResult result) {
        if(Boolean.TRUE.equals(result.getAttribute("edupro.failureCaptured")))return;
        if(!result.isSuccess()) {
            result.setAttribute("edupro.failureCaptured",true);
            Allure.addAttachment("لماذا توقفت الحالة؟",TestSupport.FailureExplanation.explain(result.getThrowable()));
            try {captureFailure();}
            catch(RuntimeException diagnostic) {if(result.getThrowable()!=null)result.getThrowable().addSuppressed(diagnostic);}
        }
    }
    private void captureFailure() {
        if(driver instanceof JavascriptExecutor script) {
            Object fields=script.executeScript("return JSON.stringify(Array.from(document.querySelectorAll('.content-body input,.content-body textarea')).map(e=>({tag:e.tagName,id:e.id,name:e.name,placeholder:e.placeholder,readonly:e.readOnly,disabled:e.disabled,shown:!!e.getClientRects().length})))");
            Allure.addAttachment("بيانات محددات الحقول",String.valueOf(fields));
            Object buttons=script.executeScript("return JSON.stringify(Array.from(document.querySelectorAll('.content-body tbody tr')).filter(r=>r.textContent.includes('EDUPRO_AUTO_')).map(r=>({actions:Array.from(r.querySelectorAll('button,svg')).map(e=>({tag:e.tagName,id:e.id,action:e.getAttribute('data-action-type'),classes:e.getAttribute('class'),shown:!!e.getClientRects().length,rect:JSON.stringify(e.getBoundingClientRect().toJSON())}))})))");
            Allure.addAttachment("محددات إجراءات السجلات المملوكة",String.valueOf(buttons));
            Object validation=script.executeScript("return JSON.stringify({messages:Array.from(document.querySelectorAll('.content-body .invalid-feedback,.content-body .text-danger,.content-body [aria-invalid=true]')).map(e=>({tag:e.tagName,name:e.getAttribute('name'),text:e.textContent,shown:!!e.getClientRects().length})),searches:Array.from(document.querySelectorAll('input[placeholder]')).filter(e=>/بحث|Search/.test(e.placeholder)).map(e=>({placeholder:e.placeholder,value:e.value,shown:!!e.getClientRects().length})),save:window.__eduproCapture||null,feedback:window.__eduproFeedback||null})");
            Allure.addAttachment("تحقق النموذج ومراقب الحفظ",String.valueOf(validation));
        }
        if(driver instanceof TakesScreenshot shot)
            Allure.addAttachment("صورة الفشل","image/png",new ByteArrayInputStream(shot.getScreenshotAs(OutputType.BYTES)),"png");
    }
    @AfterClass(alwaysRun=true)
    public void closeSession() { if(driver!=null) { driver.quit(); driver=null; } }
}
