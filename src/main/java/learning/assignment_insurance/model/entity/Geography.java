package learning.assignment_insurance.model.entity;


import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name="geographies")
@Data
public class Geography {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @OneToOne
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

}