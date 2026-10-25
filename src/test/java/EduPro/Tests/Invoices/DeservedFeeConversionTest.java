package EduPro.Tests.Invoices;

import EduPro.System_Modules.Invoices.DeservedFeeConversionPage;
import TestSupport.*;
import java.util.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Conversion is a business operation, distinct from payment collection and fee CRUD. */
public class DeservedFeeConversionTest extends MasterScenarioTest {
    private FeeConversionFixture setup() {return new FeeConversionFixture(fixtures,api,context);}

    @Test(groups={"ui","fee-conversion"},description="رسوم مستحقة — جديدة في الاستعراض قبل أي تحويل")
    public void newFeeHasNoInvoiceAndFullRemaining() {
        var f=setup();var page=new DeservedFeeConversionPage(driver,settings);
        f.assertAmounts("0",false,0);verifyOverview(page,f,"100","0","100","جديد");
    }
    @Test(groups={"ui","fee-conversion"},description="رسوم مستحقة — تحويل جزئي40 من100 وحالة الاستعراض")
    public void partiallyConvertFeeToSales() {
        var f=setup();var page=new DeservedFeeConversionPage(driver,settings);
        convert(f,page,"40");f.assertAmounts("40",false,1);
        verifyOverview(page,f,"100","40","60","جزئ");
    }
    @Test(groups={"ui","fee-conversion"},description="رسوم مستحقة — تحويل كلي100 إلى مبيعات وحالة الاستعراض")
    public void fullyConvertFeeToSales() {
        var f=setup();var page=new DeservedFeeConversionPage(driver,settings);
        convert(f,page,"100");f.assertAmounts("100",true,1);
        verifyOverview(page,f,"100","100","0","كامل");
        Assert.assertFalse(page.canConvert(f.studentName()),"Full conversion must not offer another conversion");
    }
    @Test(groups={"ui","fee-conversion"},description="رسوم مستحقة — استكمال المتبقي60 بعد تحويل40 دون تكرار100")
    public void completeRemainingAfterPartialConversion() {
        var f=setup();var page=new DeservedFeeConversionPage(driver,settings);
        convert(f,page,"40");f.assertAmounts("40",false,1);
        page.openConversion(f.studentName());page.waitForPrice("60");
        page.conversionNotes(f.beforeConversion());page.convert();f.afterConversion("60");
        f.assertAmounts("100",true,2);verifyOverview(page,f,"100","100","0","كامل");
    }
    private void convert(FeeConversionFixture f,DeservedFeeConversionPage page,String amount) {
        page.openConversion(f.studentName());page.waitForPrice("100");page.price(amount);
        page.conversionNotes(f.beforeConversion());page.convert();f.afterConversion(amount);
    }
    private void verifyOverview(DeservedFeeConversionPage page,FeeConversionFixture f,String net,String converted,String remaining,String status) {
        var row=page.readOverview(f.studentName());
        Assert.assertEquals(row.net().compareTo(new java.math.BigDecimal(net)),0,"Fee net in overview");
        Assert.assertEquals(row.converted().compareTo(new java.math.BigDecimal(converted)),0,"Converted in overview");
        Assert.assertEquals(row.remaining().compareTo(new java.math.BigDecimal(remaining)),0,"Remaining in overview");
        Assert.assertTrue(row.status().contains(status),"Fee status: "+row.status());
    }
    @Test(groups={"ui","fee-conversion","fixture-recovery-check"},description="استرجاع فاتورة التحويل الثانية بعلامتها قبل تسجيل معرفها")
    public void recoverUncapturedSecondInvoice() {
        var f=setup();var page=new DeservedFeeConversionPage(driver,settings);
        convert(f,page,"40");
        page.openConversion(f.studentName());page.waitForPrice("60");
        page.conversionNotes(f.beforeConversion());page.convert();
        // Deliberately omit the normal response/link-id capture path.
        f.recoverUncapturedInvoice("60");f.assertAmounts("100",true,2);
    }
}
