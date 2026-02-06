package learning.assignment_insurance.model.entity.metadata;

import jakarta.persistence.*;
import learning.assignment_insurance.util.FeeType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "fee_configurations")
@Data
public class FeeConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name; // ex: “Standard broker fee”

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private FeeType type;

    @Column(precision = 8, scale = 4, nullable = false)
    private BigDecimal percentage;

    @Column
    private LocalDate effectiveFrom;

    @Column
    private LocalDate effectiveTo;

    @Column(nullable = false)
    private boolean active = true;
}
