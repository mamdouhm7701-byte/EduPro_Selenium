package TestSupport;
import EduPro.System_Modules.DocumentPage;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
public abstract class DocumentScenarioTest extends MasterScenarioTest {
    private OwnedRecord pending;
    private SaveObserver observer;
    private boolean observed;
    private EduPro.Models.DocumentData createdData;
    private OwnedRecord create(DocumentPage page,String kind,String endpoint,String purpose) {
        pending=fixtures.reserve(endpoint,kind+"-"+purpose,"notes");observed=false;
        var data=new DocumentFixtures(fixtures,context,api).prepare(kind,pending);
        createdData=data;
        page.openNew();observer=new SaveObserver(driver);observer.watch(fixtures.saveIdentity(pending));observed=true;
        try {page.fill(data);}
        catch(EduPro.Models.UnavailableUiOperation unavailable) {throw new org.testng.SkipException(unavailable.getMessage(),unavailable);}
        fixtures.retainUncertainSave(pending);
        page.save();fixtures.captured(pending,observer.savedId());
        DocumentAssertions.verify(kind,data,fixtures.read(pending),fixtures);
        OwnedRecord completed=pending;pending=null;observer=null;observed=false;
        return completed;
    }
    protected void addAndVerify(DocumentPage page,String kind,String endpoint) {
        var record=create(page,kind,endpoint,"add");
        var saved=fixtures.read(record);
        String field=verificationField(kind),expected=initialValue(kind,record);
        assertSavedValue(apiValue(saved,kind),expected);
        page.openEdit(saved.path("id").asInt(),record.name());page.waitForValue(field,expected);Assert.assertEquals(page.value(field),expected);
    }
    protected void editAndVerify(DocumentPage page,String kind,String endpoint) {
        var record=create(page,kind,endpoint,"edit-setup");
        int id=fixtures.read(record).path("id").asInt();
        String field=verificationField(kind),before=initialValue(kind,record),changed=kind.equals("BenefitDeduction")?"35":quantityKind(kind)?"2":record.name()+"_EDIT";
        page.openEdit(id,record.name());page.waitForValue(field,before);
        var updateObserver=new SaveObserver(driver);updateObserver.watch(fixtures.saveIdentity(record));
        page.value(field,changed);page.waitForValue(field,changed);page.save();updateObserver.awaitSuccessfulResponse();
        assertSavedValue(apiValue(fixtures.read(record),kind),changed);
        DocumentAssertions.verify(kind,createdData,fixtures.read(record),fixtures,quantityKind(kind)?"2":"1",kind.equals("BenefitDeduction")?"35":"25");
        page.openEdit(id,record.name());page.waitForValue(field,changed);Assert.assertEquals(page.value(field),changed);
    }
    private boolean quantityKind(String kind) {return java.util.Set.of("AdditionOrder","ExchangeOrder").contains(kind);}
    private String verificationField(String kind) {return kind.equals("BenefitDeduction")?"value":quantityKind(kind)?"quantity":"notes";}
    private String initialValue(String kind,OwnedRecord record) {return kind.equals("BenefitDeduction")?"25":quantityKind(kind)?"1":record.name();}
    private com.fasterxml.jackson.databind.JsonNode apiValue(com.fasterxml.jackson.databind.JsonNode saved,String kind) {
        return saved.at(kind.equals("DeservedFee")?"/invoiceLines/0/notes":quantityKind(kind)?"/lines/0/quantity":"/"+verificationField(kind));
    }
    private void assertSavedValue(com.fasterxml.jackson.databind.JsonNode actual,String expected) {
        if(actual.isNumber())Assert.assertEquals(actual.decimalValue().compareTo(new java.math.BigDecimal(expected)),0);
        else Assert.assertEquals(actual.asText(),expected);
    }
    protected void deleteAndVerify(DocumentPage page,String kind,String endpoint) {
        var record=create(page,kind,endpoint,"delete-setup");
        var saved=fixtures.read(record);
        page.delete(saved.path("id").asInt(),saved.path("code").asText(),record.name());fixtures.awaitDeleted(record);
        Assert.assertTrue(fixtures.read(record).isNull());
    }
    @AfterMethod(alwaysRun=true) public void collectPendingSave() {
        if(pending!=null && fixtures!=null) {
            if(!observed)fixtures.releaseUnwritten(pending);
            else if(observer.peekId()>0)fixtures.captured(pending,observer.peekId());
            else if(observer.definitelyUnwritten())fixtures.releaseUnwritten(pending);
            else fixtures.retainUncertainSave(pending);
        }
        pending=null;observer=null;observed=false;
    }
}
