package TestSupport;

import EduPro.Models.WorkContext;
import EduPro.Utilities.Settings;
import com.fasterxml.jackson.databind.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/** Fixture and assertion transport only. UI scenarios never delegate their tested action here. */
public final class ApiSession {
    public static final ObjectMapper JSON=new ObjectMapper();
    private final HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(25)).build();
    private final Settings settings;
    private final WorkContext context;
    private final String token;
    public ApiSession(WebDriver driver,Settings settings,WorkContext context) {
        this.settings=settings;this.context=context;
        token=(String)((JavascriptExecutor)driver).executeScript("return localStorage.getItem('@ACCESS_TOKEN')");
        if(token==null || token.isBlank() || context.branchId()<=0 || context.fiscalYear().isBlank())
            throw new IllegalStateException("A verified authenticated work context is required");
    }
    public JsonNode get(String path) {return request("GET",path,null);}
    public JsonNode create(String path,Map<String,Object> data) {return request("POST",path,data);}
    public void delete(String path) {request("DELETE",path,null);}
    private JsonNode request(String method,String path,Object body) {
        try {
            var request=HttpRequest.newBuilder(URI.create(settings.apiUrl()+path)).timeout(Duration.ofSeconds(40))
                    .header("Authorization","Bearer "+token).header("Branch",Integer.toString(context.branchId()))
                    .header("FiscalYear",context.fiscalYear()).header("Language","ar")
                    .header("Content-Type","application/json")
                    .method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body))).build();
            var response=client.send(request,HttpResponse.BodyHandlers.ofString());
            if(response.statusCode()==404) return JSON.nullNode();
            if(response.statusCode()<200 || response.statusCode()>=300)
                throw new IllegalStateException(method+" "+path+" returned "+response.statusCode()+": "+response.body());
            return response.body().isBlank()?JSON.nullNode():JSON.readTree(response.body());
        } catch(InterruptedException e) {Thread.currentThread().interrupt();throw new IllegalStateException("API operation interrupted",e);}
        catch(java.io.IOException e) {throw new IllegalStateException("API operation failed: "+method+" "+path,e);}
    }
    public List<JsonNode> list(String endpoint) {
        JsonNode root=get(endpoint);
        if(root.isArray()) {var values=new ArrayList<JsonNode>();root.forEach(values::add);return values;}
        for(String key:List.of("items","data","results"))
            if(root.path(key).isArray()) {var values=new ArrayList<JsonNode>();root.path(key).forEach(values::add);return values;}
        throw new IllegalStateException("Expected a record list from "+endpoint);
    }
}
