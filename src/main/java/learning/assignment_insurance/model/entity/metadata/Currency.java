package learning.assignment_insurance.model.entity.metadata;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "currencies")
public class Currency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 3)
    private String code; // EUR, RON, USD

    @Column(nullable = false, length = 100)
    private String name;

    @Column(precision = 19, scale = 6, nullable = false)
    private BigDecimal exchangeRateToBase;

    @Column(nullable = false)
    private boolean active = true;
}