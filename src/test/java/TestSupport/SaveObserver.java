package TestSupport;

import java.time.Duration;
import java.util.Map;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Captures only the id/status of this scenario's own save; never records tokens or unrelated payloads. */
public final class SaveObserver {
    private final WebDriver driver;
    public SaveObserver(WebDriver driver) {this.driver=driver;}
    public void watch(Map<String,Object> identity) {
        ((JavascriptExecutor)driver).executeScript("""
            window.__eduproCapture = {...arguments[0], savedId:0, status:0, sent:false, anyWriteSent:false, pendingWrites:0, allWritesRejected:true, requests:[], formEvents:[]};
            if (!window.__eduproCaptureInstalled) {
              window.__eduproCaptureInstalled = true;
              document.addEventListener('click',event=>{
                const button=event.target.closest?.('button[data-action-type="save"]');
                if(button && window.__eduproCapture)window.__eduproCapture.formEvents.push({type:'save-click',disabled:button.disabled});
              },true);
              document.addEventListener('submit',event=>{
                if(window.__eduproCapture)window.__eduproCapture.formEvents.push({type:'form-submit'});
              },true);
              document.addEventListener('invalid',event=>{
                const e=event.target;
                if(window.__eduproCapture)window.__eduproCapture.formEvents.push({type:'native-invalid',field:e.name||e.id,message:e.validationMessage});
              },true);
              const open=XMLHttpRequest.prototype.open,send=XMLHttpRequest.prototype.send;
              XMLHttpRequest.prototype.open=function(method,url,...rest) {this.__eduproMethod=method;this.__eduproUrl=url;return open.call(this,method,url,...rest);};
              XMLHttpRequest.prototype.send=function(body) {
                let owned=false;
                const capture=window.__eduproCapture;
                let requestInfo=null;
                if(capture && ['POST','PUT'].includes(String(this.__eduproMethod||'').toUpperCase())) {
                  requestInfo={method:this.__eduproMethod,path:new URL(this.__eduproUrl,location.href).pathname,matched:false,status:0};capture.requests.push(requestInfo);
                  capture.anyWriteSent=true;capture.pendingWrites++;
                  this.addEventListener('loadend',()=>{requestInfo.status=this.status;capture.pendingWrites--;if(this.status<400||this.status>=500)capture.allWritesRejected=false;});
                }
                try {const c=window.__eduproCapture,p=JSON.parse(body),path=new URL(this.__eduproUrl,location.href).pathname.toLowerCase(),endpoint='/'+c.endpoint.toLowerCase(),onEndpoint=path.endsWith(endpoint)||path.includes(endpoint+'/'),raw=c?.field.startsWith('/')?c.field.slice(1).split('/').reduce((v,k)=>v?.[k],p):p[c?.field],v=String(raw??'');owned=c && onEndpoint && ['POST','PUT'].includes(String(this.__eduproMethod||'').toUpperCase()) && (c.exact?v===c.exact:v.startsWith(c.prefix));}catch(e){}
                if(requestInfo)requestInfo.matched=owned;
                if(owned){const c=window.__eduproCapture;c.sent=true;this.addEventListener('load',()=>{c.status=this.status;if(this.status>=200&&this.status<300){try{const r=JSON.parse(this.responseText);c.savedId=Number(typeof r==='number'||typeof r==='string'?r:r.id||r.data?.id||0);}catch(e){}}});}
                return send.call(this,body);
              };
            }
            """,identity);
    }
    public int peekId() {return ((Number)((JavascriptExecutor)driver).executeScript("return window.__eduproCapture?.savedId || 0")).intValue();}
    public int ownedResponseStatus() {return ((Number)((JavascriptExecutor)driver).executeScript("return window.__eduproCapture?.sent ? window.__eduproCapture.status : 0")).intValue();}
    public boolean definitelyUnwritten() {return (Boolean)((JavascriptExecutor)driver).executeScript("const c=window.__eduproCapture;return !!c && (!c.anyWriteSent || (c.pendingWrites===0 && c.allWritesRejected))");}
    public int savedId() {
        return new WebDriverWait(driver,Duration.ofSeconds(25)).until(d -> {
            Object raw=((JavascriptExecutor)d).executeScript("return window.__eduproCapture?.savedId || 0");
            int id=((Number)raw).intValue();return id>0?id:null;
        });
    }
    public void awaitSuccessfulResponse() {
        new WebDriverWait(driver,Duration.ofSeconds(25)).until(d -> {
            int status=((Number)((JavascriptExecutor)d).executeScript("return window.__eduproCapture?.status || 0")).intValue();
            if(status>=400)throw new IllegalStateException("Owned save request was rejected with HTTP "+status);
            return status>=200 && status<300;
        });
    }
}
