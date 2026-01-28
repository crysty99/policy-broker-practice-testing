package learning.assignment_insurance.util.builders;

import learning.assignment_insurance.dto.building.BuildingUpdateDTO;
import learning.assignment_insurance.model.embeddable.Address;
import learning.assignment_insurance.util.BuildingType;

import java.math.BigDecimal;

public final class BuildingUpdateDTOBuilder {

    private final BuildingUpdateDTO dto = new BuildingUpdateDTO();

    public static BuildingUpdateDTOBuilder empty() {
        return new BuildingUpdateDTOBuilder();
    }

    public BuildingUpdateDTOBuilder cityId(Long v) {
        dto.setCityId(v);
        return this;
    }

    public BuildingUpdateDTOBuilder year(Integer v) {
        dto.setConstructionYear(v);
        return this;
    }

    public BuildingUpdateDTOBuilder type(BuildingType v) {
        dto.setBuildingType(v);
        return this;
    }

    public BuildingUpdateDTOBuilder insuredValue(BigDecimal v) {
        dto.setInsuredValue(v);
        return this;
    }

    public BuildingUpdateDTOBuilder address(Address v) {
        dto.setAddress(v);
        return this;
    }

    public BuildingUpdateDTO build() {
        return dto;
    }
}