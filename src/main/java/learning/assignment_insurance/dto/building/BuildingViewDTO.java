package learning.assignment_insurance.dto.building;

import learning.assignment_insurance.generated.model.BuildingType;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
@Deprecated
@Data
@AllArgsConstructor
public class BuildingViewDTO {
    private Long id;

    // address
    private String street;
    private String number;
    private String zipCode;

    private Integer constructionYear;
    private BuildingType buildingType;
    private Integer numberOfFloors;
    private Double surfaceArea;
    private BigDecimal insuredValue;

    // geography
    private Long cityId;
    private String cityName;
    private Long countyId;
    private String countyName;
    private Long countryId;
    private String countryName;

    // owner summary
    private Long ownerId;
    private String ownerName;
}