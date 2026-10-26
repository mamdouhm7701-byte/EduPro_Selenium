package EduPro.System_Modules.EmployeeMovements;

import EduPro.Bots.ElementActions;
import EduPro.Utilities.Settings;
import org.openqa.selenium.*;

/** Payroll is a calculation procedure and a results list, not a master-data CRUD form. */
public final class PayrollOverviewPage {
  private final WebDriver driver;
  private final Settings settings;
  private final ElementActions actions;
  private final By month =
      By.xpath(
          "//div[contains(@class,'v-select')][@name='month' or @name='fromMonth' or @label-text='month'] | //label[normalize-space()='شهر']/following-sibling::*//div[contains(@class,'v-select')]");
  private final By year =
      By.xpath(
          "//div[contains(@class,'v-select')][@name='year' or @name='fromYear' or @label-text='year'] | //label[normalize-space()='سنة']/following-sibling::*//div[contains(@class,'v-select')]");

  public PayrollOverviewPage(WebDriver driver, Settings settings) {
    this.driver = driver;
    this.settings = settings;
    actions = new ElementActions(driver, settings);
  }

  public void openCalculation() {
    driver.get(settings.baseUrl() + "/#/calculateSalary");
    driver.navigate().refresh();
    actions.waits.visibleElement(By.cssSelector("div.v-select[name='employee']"));
    actions.waits.visibleElement(month);
    actions.waits.visibleElement(year);
  }

  public boolean hasEmployeeScope() {
    return actions.waits.visible(By.cssSelector("div.v-select[name='employee']"));
  }

  public boolean hasPeriodScope() {
    return actions.waits.visible(month) && actions.waits.visible(year);
  }

  public void openResults() {
    driver.get(settings.baseUrl() + "/#/salary/");
    driver.navigate().refresh();
    actions.waits.visibleElement(
        By.xpath("//table/thead//th[contains(normalize-space(.),'اسم الموظف')]"));
    actions.waits.visibleElement(
        By.xpath("//table/thead//th[contains(normalize-space(.),'الراتب')]"));
    actions.waits.settled();
  }

  public String columns() {
    return actions.waits.visibleElement(By.cssSelector("table thead")).getText();
  }

  public boolean hasSalaryColumn() {
    return !actions
        .waits
        .visibleElement(By.xpath("//table/thead//th[contains(normalize-space(.),'الراتب')]"))
        .getText()
        .isBlank();
  }
}
