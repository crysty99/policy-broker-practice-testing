package learning.assignment_insurance.util;

//import learning.assignment_insurance.dto.building.BuildingCreateDTO;
//import learning.assignment_insurance.dto.building.BuildingUpdateDTO;
import learning.assignment_insurance.generated.model.Address;
import learning.assignment_insurance.generated.model.BuildingCreateDTO;
import learning.assignment_insurance.generated.model.BuildingType;
import learning.assignment_insurance.generated.model.BuildingUpdateDTO;
//import learning.assignment_insurance.model.embeddable.Address;
//import learning.assignment_insurance.model.embeddable.RiskIndicators;
import learning.assignment_insurance.generated.model.RiskIndicators;
import learning.assignment_insurance.model.entity.Building;
import learning.assignment_insurance.model.entity.geography.City;
import learning.assignment_insurance.model.entity.Client;

import java.math.BigDecimal;

public class BuildingTestData {

    private BuildingTestData() {}

    public static Client client(Long id, String name) {
        Client c = new Client();
        c.setId(id);
        c.setName(name);
        return c;
    }

    public static City city(Long id, String name) {
        City c = new City();
        c.setId(id);
        c.setName(name);
        return c;
    }

    public static Address address(String street, String number, String zip) {
        return new Address().street(street).number(number).zipCode(zip);
    }

    public static RiskIndicators risk(boolean flood, boolean earthquake) {
        return new RiskIndicators().earthquakeZone(earthquake).floodZone(flood);
    }


    public static BuildingCreateDTO validCreateDTO() {
        return new BuildingCreateDTO()
                .cityId(20L)
                .constructionYear(2010)
                .buildingType(learning.assignment_insurance.generated.model.BuildingType.OFFICE)
                .numberOfFloors(5)
                .surfaceArea(300.0)
                .insuredValue(new BigDecimal("250000.00"))
                .riskIndicators(risk(false, true))
                .address(address("street", "number", "zipcode"));
    }

    public static BuildingUpdateDTO fullUpdateDTO() {
        return new BuildingUpdateDTO()
                .cityId(30L)
                .address(address("street2", "number2", "zipcode2"))
                .constructionYear(2020)
                .buildingType(learning.assignment_insurance.generated.model.BuildingType.OFFICE)
                .surfaceArea(300.0)
                .numberOfFloors(4)
                .insuredValue(new BigDecimal("250000.00"))
                .riskIndicators(risk(true, false));
    }

    public static BuildingUpdateDTO emptyUpdateDTO() {
        return new BuildingUpdateDTO(); // PATCH semantics (null = don't change)
    }

    public static Building existingBuilding(Long id, Client owner, City city) {
        Building b = new Building();
        b.setId(id);
        b.setOwner(owner);
        b.setCity(city);
        b.setAddress(learning.assignment_insurance.model.embeddable.Address.toEmbeddable(address("street", "number", "zipcode")));
        b.setConstructionYear(2000);
        b.setBuildingType(BuildingType.RESIDENTIAL);
        b.setSurfaceArea(120.0);
        b.setNumberOfFloors(3);
        b.setInsuredValue(new BigDecimal("100000.00"));
        b.setRiskIndicators(learning.assignment_insurance.model.embeddable.RiskIndicators.toEmbeddable(risk(false, true)));
        return b;
    }
}
