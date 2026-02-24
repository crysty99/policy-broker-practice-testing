package learning.assignment_insurance.model.entity.metadata;

import jakarta.persistence.*;
import lombok.Data;
import learning.assignment_insurance.generated.model.BuildingType;

import learning.assignment_insurance.generated.model.BuildingType;
import learning.assignment_insurance.util.RiskLevel;

import java.math.BigDecimal;

@Entity
@Table(name = "risk_factor_configurations")
@Data
public class RiskFactorConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RiskLevel level;

    /**
     * if risk COUNTRY/COUNTY/CITY: reference entity id (Country/County/City)
     *      -> BUILDING_TYPE: can be null
     */
    @Column(name = "reference_id")
    private Long referenceId;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private BuildingType buildingType;


    @Column(precision = 8, scale = 4, nullable = false)
    private BigDecimal adjustmentPercentage; //ex 0.05 = +5%, -0.03 = -3%

    @Column(nullable = false)
    private boolean active = true;
}