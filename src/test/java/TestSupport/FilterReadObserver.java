package TestSupport;
import io.qameta.allure.Allure;
import org.openqa.selenium.*;
/** Observe filter GETs and their response order; never retain headers, tokens or response bodies. */
public final class FilterReadObserver {
    private final WebDriver driver;
    public FilterReadObserver(WebDriver driver,String endpoint) {
        this.driver=driver;
        ((JavascriptExecutor)driver).executeScript("""
            window.__eduproFilterReads={endpoint:arguments[0].toLowerCase(),requests:[]};
            if(!window.__eduproFilterReadsInstalled) {
              window.__eduproFilterReadsInstalled=true;
              const open=XMLHttpRequest.prototype.open,send=XMLHttpRequest.prototype.send;
              XMLHttpRequest.prototype.open=function(method,url,...rest){this.__eduproReadMethod=method;this.__eduproReadUrl=url;return open.call(this,method,url,...rest);};
              XMLHttpRequest.prototype.send=function(body){
                const capture=window.__eduproFilterReads,url=new URL(this.__eduproReadUrl,location.href);
                if(capture && String(this.__eduproReadMethod).toUpperCase()==='GET' && url.pathname.toLowerCase().endsWith('/'+capture.endpoint)) {
                  for(const key of [...url.searchParams.keys()])if(/password|token|secret|authorization/i.test(key))url.searchParams.set(key,'[redacted]');
                  const request={sequence:capture.requests.length+1,path:url.pathname+url.search,startedMs:performance.now(),status:0};capture.requests.push(request);
                  this.addEventListener('loadend',()=>{request.completedMs=performance.now();request.status=this.status;});
                }
                return send.call(this,body);
              };
            }
            """,endpoint);
    }
    public void attach() {
        try {Allure.addAttachment("طلبات الفلتر وترتيب وصولها دون محتوى الاستجابات",String.valueOf(((JavascriptExecutor)driver).executeScript("return JSON.stringify(window.__eduproFilterReads||null)")));}
        catch(WebDriverException unavailable) {Allure.addAttachment("دليل الفلتر غير متاح",unavailable.getClass().getSimpleName());}
    }
}
