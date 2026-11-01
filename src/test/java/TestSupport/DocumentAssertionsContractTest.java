package TestSupport;

import org.testng.annotations.Test;

public class DocumentAssertionsContractTest {
  @Test(groups = "local")
  public void correctCashPaymentPasses() throws Exception {
    DocumentAssertions.verifyCashPayment(
        ApiSession.JSON.readTree("{\"payments\":[{\"safeId\":7,\"value\":10}]}"), 7, "10");
  }

  @Test(groups = "local", expectedExceptions = AssertionError.class)
  public void wrongSafeFailsEvenWhenAmountMatches() throws Exception {
    DocumentAssertions.verifyCashPayment(
        ApiSession.JSON.readTree("{\"payments\":[{\"safeId\":8,\"value\":10}]}"), 7, "10");
  }

  @Test(groups = "local", expectedExceptions = AssertionError.class)
  public void missingPaymentFailsEvenWhenHeaderAmountMatches() throws Exception {
    DocumentAssertions.verifyCashPayment(
        ApiSession.JSON.readTree("{\"voucherValue\":10,\"payments\":[]}"), 7, "10");
  }

  @Test(groups = "local", expectedExceptions = AssertionError.class)
  public void wrongPaymentAmountFails() throws Exception {
    DocumentAssertions.verifyCashPayment(
        ApiSession.JSON.readTree("{\"payments\":[{\"safeId\":7,\"value\":9}]}"), 7, "10");
  }
}
