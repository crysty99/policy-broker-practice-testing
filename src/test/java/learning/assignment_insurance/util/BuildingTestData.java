package learning.assignment_insurance.util;

import learning.assignment_insurance.dto.building.BuildingCreateDTO;
import learning.assignment_insurance.dto.building.BuildingUpdateDTO;
import learning.assignment_insurance.model.embeddable.Address;
import learning.assignment_insurance.model.embeddable.RiskIndicators;
import learning.assignment_insurance.model.entity.Building;
import learning.assignment_insurance.model.entity.City;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.util.BuildingType;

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
        return new Address(street, number, zip);
    }

    public static RiskIndicators risk(boolean flood, boolean earthquake) {
        return new RiskIndicators(flood, earthquake);
    }


    public static BuildingCreateDTO validCreateDTO() {
        BuildingCreateDTO dto = new BuildingCreateDTO();
        dto.setCityId(20L);
        dto.setConstructionYear(2010);
        dto.setBuildingType(BuildingType.OFFICE);
        dto.setNumberOfFloors(5);
        dto.setSurfaceArea(300.0);
        dto.setInsuredValue(new BigDecimal("250000.00"));
        dto.setRiskIndicators(risk(false, true));
        dto.setAddress(address("street", "number", "zipcode"));
        return dto;
    }

    public static BuildingUpdateDTO fullUpdateDTO() {
        BuildingUpdateDTO dto = new BuildingUpdateDTO();
        dto.setCityId(30L);
        dto.setAddress(address("street2", "number2", "zipcode2"));
        dto.setConstructionYear(2020);
        dto.setBuildingType(BuildingType.OFFICE);
        dto.setSurfaceArea(300.0);
        dto.setNumberOfFloors(4);
        dto.setInsuredValue(new BigDecimal("250000.00"));
        dto.setRiskIndicators(risk(true, false));
        return dto;
    }

    public static BuildingUpdateDTO emptyUpdateDTO() {
        return new BuildingUpdateDTO(); // PATCH semantics (null = don't change)
    }

    public static Building existingBuilding(Long id, Client owner, City city) {
        Building b = new Building();
        b.setId(id);
        b.setOwner(owner);
        b.setCity(city);
        b.setAddress(address("street", "number", "zipcode"));
        b.setConstructionYear(2000);
        b.setBuildingType(BuildingType.RESIDENTIAL);
        b.setSurfaceArea(120.0);
        b.setNumberOfFloors(3);
        b.setInsuredValue(new BigDecimal("100000.00"));
        b.setRiskIndicators(risk(false, true));
        return b;
    }
}
