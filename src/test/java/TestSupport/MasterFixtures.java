package TestSupport;

import EduPro.Models.MasterData;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.*;

/** Required business dependencies for each master, all owned by the current scenario. */
public final class MasterFixtures {
    private final OwnedRecords fixtures;
    public MasterFixtures(OwnedRecords fixtures) {this.fixtures=fixtures;}
    public record Prepared(MasterData ui,Map<String,Object> extras) {}
    public Prepared prepare(String kind,String name) {
        MasterData ui=MasterData.named(name);
        Map<String,Object> extras=new LinkedHashMap<>();
        switch(kind) {
            case "Bank" -> {ui.field("accountNumber","100200300");extras.put("accountNumber","100200300");}
            case "PaymentMethod" -> dependency(ui,extras,"bankName","bankId",fixtures.createMaster("Banks","payment-bank"));
            case "Driver" -> dependency(ui,extras,"area","areaId",fixtures.createMaster("Areas","driver-area"));
            case "Bus" -> {
                var area=fixtures.createMaster("Areas","bus-area");
                var driver=fixtures.createMaster("Drivers","bus-driver",Map.of("areaId",id(area)));
                dependency(ui,extras,"area","areaId",area);dependency(ui,extras,"driver","driverId",driver);
                String plate="AUTO"+UUID.randomUUID().toString().substring(0,8);
                ui.field("plateNumber",plate).field("passengerCount","20");extras.put("plateNumber",plate);extras.put("passengerCount",20);
            }
            case "Discount" -> {
                var category=fixtures.createMaster("ServicesCategories","discount-category");
                var service=fixtures.createMaster("Services","discount-service",Map.of("serviceCategoryId",id(category),"serviceFees",100));
                ui.choice("discountType","قيمه").choice("service",service.name()).field("discountValue","5");
                extras.put("valueType","value");extras.put("value",5);
                extras.put("services",List.of(Map.of("serviceId",id(service),"arabicName",service.name(),"englishName",service.name())));
            }
            case "Service" -> {
                dependency(ui,extras,"serviceCategory","serviceCategoryId",fixtures.createMaster("ServicesCategories","service-category"));
                ui.field("serviceFees","100");extras.put("serviceFees",100);
            }
            case "Stage" -> {ui.field("rowsCount","12");extras.put("rowsCount",12);}
            case "Row" -> dependency(ui,extras,"stage","stageId",fixtures.createMaster("Stages","row-stage",Map.of("rowsCount",12)));
            case "Classroom" -> {
                var stage=fixtures.createMaster("Stages","class-stage",Map.of("rowsCount",12));
                ui.choice("stage",stage.name()).choice("row","الصف الأول").field("studentsCount","20");
                extras.put("stageId",id(stage));extras.put("row",1);extras.put("studentsCount",20);
            }
            case "SalaryItem" -> {
                ui.choice("type","إستحقاقات").choice("nature","قيمة");extras.put("itemType","earning");extras.put("nature","value");
            }
            default -> { }
        }
        return new Prepared(ui,extras);
    }
    private int id(OwnedRecord record) {return fixtures.awaitRecord(record).path("id").asInt();}
    private void dependency(MasterData ui,Map<String,Object> extras,String field,String property,OwnedRecord record) {
        ui.choice(field,record.name());extras.put(property,id(record));
    }
}
