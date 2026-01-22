package learning.assignment_insurance.model.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "identifier_history")
@Data
public class IdentifierHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Client client;

    @Column(nullable = false)
    private String oldIdentifier;

    @Column(nullable = false)
    private String changedBy;

    private LocalDateTime changedAt = LocalDateTime.now();

    @Column(length = 2000)
    private String reason;
}
