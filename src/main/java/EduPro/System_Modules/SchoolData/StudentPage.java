package EduPro.System_Modules.SchoolData;

import EduPro.Models.MasterData;
import EduPro.System_Modules.EntityPage;
import EduPro.Utilities.Settings;
import java.time.LocalDate;
import java.util.Set;
import org.openqa.selenium.*;

public class StudentPage extends EntityPage {
  public StudentPage(WebDriver driver, Settings settings) {
    super(driver, settings, "students/");
  }

  @Override
  public void fieldValue(String field, String value) {
    if (Set.of("arabicName", "englishName", "phone", "birthDate", "registrationDate", "idNumber")
        .contains(field)) actions.click(By.xpath("(//*[@role='tablist']//*[@role='tab'])[1]"));
    super.fieldValue(field, value);
  }

  @Override
  public void fill(MasterData data) {
    Set<String> education = Set.of("stage", "row", "classRoom");
    data.fields()
        .forEach(
            (name, value) -> {
              if (name.equals("birthDate") || name.equals("registrationDate"))
                fields.date(name, LocalDate.parse(value));
              else fields.type(name, value);
            });
    data.choices()
        .forEach(
            (name, value) -> {
              if (!education.contains(name)) fields.select(name, value);
            });
    if (data.choices().keySet().stream().anyMatch(education::contains)) {
      actions.click(By.xpath("//*[@role='tab'][contains(normalize-space(.),'المرحلة')]"));
      data.choices()
          .forEach(
              (name, value) -> {
                if (education.contains(name)) fields.select(name, value);
              });
    }
  }
}
