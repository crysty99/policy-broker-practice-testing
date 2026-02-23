package learning.assignment_insurance.dto.building;

import learning.assignment_insurance.generated.model.BuildingType;

import lombok.Data;
@Deprecated
@Data
public class BuildingSearchDTO {
    private String street;
    private String cityName;
    private String countyName;
    private String countryName;
    private BuildingType buildingType;
    private Integer constructionYearFrom;
    private Integer constructionYearTo;
    private Double minSurfaceArea;
    private Double maxSurfaceArea;
    private Double minInsuredValue;
    private Double maxInsuredValue;
    private String ownerName;
}
