package learning.assignment_insurance.repository;

import learning.assignment_insurance.generated.model.BuildingType;
import learning.assignment_insurance.model.entity.metadata.RiskFactorConfiguration;
//import learning.assignment_insurance.util.BuildingType;
import learning.assignment_insurance.util.RiskLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RiskFactorConfigurationRepository extends JpaRepository<RiskFactorConfiguration, Long> {

    List<RiskFactorConfiguration> findByActiveTrueAndLevelAndReferenceId(RiskLevel level, Long referenceId);

    List<RiskFactorConfiguration> findByActiveTrueAndLevelAndBuildingType(RiskLevel level, BuildingType buildingType);
}
