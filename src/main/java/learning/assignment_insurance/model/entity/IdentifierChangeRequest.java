package learning.assignment_insurance.model.entity;

import jakarta.persistence.*;
//import learning.assignment_insurance.util.ClientType;
import learning.assignment_insurance.generated.model.ClientType;
import learning.assignment_insurance.util.RequestStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "identifier_change_requests")
@Data
public class IdentifierChangeRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Client client;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClientType requestedType;

    @Column(nullable = false)
    private String requestedIdentifier;

    @Column(length = 2000)
    private String reason;

    @Column(nullable = false)
    private String requestedBy; // username / broker

    private LocalDateTime requestedAt = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    private RequestStatus status = RequestStatus.PENDING; // PENDING, APPROVED, REJECTED

    private String reviewedBy;

    private LocalDateTime reviewedAt;

    @Column(length = 2000)
    private String reviewComment;
}
