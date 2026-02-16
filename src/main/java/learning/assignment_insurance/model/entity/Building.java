package learning.assignment_insurance.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import learning.assignment_insurance.generated.model.BuildingType;
import learning.assignment_insurance.model.embeddable.Address;
import learning.assignment_insurance.model.embeddable.RiskIndicators;
import learning.assignment_insurance.model.entity.geography.City;
//import learning.assignment_insurance.util.BuildingType;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name="buildings")
@Data
public class Building {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "city_id", nullable = false)
    private City city;

    @Embedded
    private Address address;

    @Column
    @Min(value = 0, message = "Construction year must be valid")
    @Max(value = 9999, message = "Construction year must be valid")
    private Integer constructionYear;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BuildingType buildingType;

    @Column
    @Min(value = 1, message = "Number of floors must be valid")
    @Max(value = 9999, message = "Number of floors must be valid")
    private Integer numberOfFloors;

    @Column
    @DecimalMin(value = "0.0", message = "Surface area must be greater than 0")
    private Double surfaceArea;

    @Column(precision = 19, scale = 2)
    @DecimalMin(value = "0.0", message = "Insured value must not be negative")
    private BigDecimal insuredValue;

    @Embedded
    private RiskIndicators riskIndicators;
}
