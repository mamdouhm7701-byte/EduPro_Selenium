package TestSupport;

import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.support.ui.FluentWait;

public class OwnedRecords implements AutoCloseable {
    private final ApiSession api;
    private final List<OwnedRecord> owned=new ArrayList<>();
    private final Path journal=Path.of("target","fixture-journals",UUID.randomUUID()+".json");
    public OwnedRecords(ApiSession api) {this.api=api;}
    public OwnedRecord reserve(String endpoint,String purpose) {
        String marker="EDUPRO_AUTO_"+UUID.randomUUID().toString().replace("-","").substring(0,12);
        OwnedRecord record=new OwnedRecord(endpoint,marker+"_"+purpose,marker);
        owned.add(record);persist();return record;
    }
    public OwnedRecord createMaster(String endpoint,String purpose) {
        return createMaster(endpoint,purpose,Map.of());
    }
    public OwnedRecord createMaster(String endpoint,String purpose,Map<String,Object> extras) {
        OwnedRecord record=reserve(endpoint,purpose);
        Map<String,Object> data=new LinkedHashMap<>(extras);
        data.put("arabicName",record.name());data.put("englishName",record.name());data.put("notes",record.marker());
        api.create(endpoint,data);awaitRecord(record);return record;
    }
    public JsonNode read(OwnedRecord record) {
        return api.list(record.endpoint()).stream()
                .filter(r -> r.path("arabicName").asText().startsWith(record.marker()+"_"))
                .findFirst().orElse(ApiSession.JSON.nullNode());
    }
    public JsonNode awaitRecord(OwnedRecord record) {
        return new FluentWait<>(record).withTimeout(Duration.ofSeconds(20)).pollingEvery(Duration.ofMillis(350))
                .until(r -> {JsonNode value=read(r);return value.isNull()?null:value;});
    }
    public void awaitDeleted(OwnedRecord record) {
        new FluentWait<>(record).withTimeout(Duration.ofSeconds(20)).pollingEvery(Duration.ofMillis(350)).until(r -> read(r).isNull());
    }
    private void persist() {
        try {Files.createDirectories(journal.getParent());ApiSession.JSON.writerWithDefaultPrettyPrinter().writeValue(journal.toFile(),owned);}
        catch(java.io.IOException e) {throw new IllegalStateException("Cannot journal owned test records",e);}
    }
    @Override public void close() {
        List<Throwable> errors=new ArrayList<>();
        var reverse=new ArrayList<>(owned);Collections.reverse(reverse);
        for(var record:reverse) {
            try {
                JsonNode value=read(record);
                if(!value.isNull()) {
                    if(!value.path("arabicName").asText().startsWith(record.marker()+"_") || value.path("id").asInt()<=0)
                        throw new IllegalStateException("Ownership verification failed; cleanup refused");
                    api.delete(record.endpoint()+"/"+value.path("id").asInt());awaitDeleted(record);
                }
                owned.remove(record);persist();
            } catch(RuntimeException e) {errors.add(e);}
        }
        if(!errors.isEmpty()) {var error=new AssertionError("Fixture cleanup failed; journal retained: "+journal);errors.forEach(error::addSuppressed);throw error;}
    }
}
