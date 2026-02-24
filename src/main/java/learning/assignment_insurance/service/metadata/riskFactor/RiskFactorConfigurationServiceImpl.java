package learning.assignment_insurance.service.metadata.riskFactor;

import jakarta.persistence.EntityNotFoundException;
import learning.assignment_insurance.dto.metadata.riskFactor.RiskFactorConfigurationCreateDTO;
import learning.assignment_insurance.dto.metadata.riskFactor.RiskFactorConfigurationUpdateDTO;
import learning.assignment_insurance.dto.metadata.riskFactor.RiskFactorConfigurationViewDTO;
import learning.assignment_insurance.model.entity.metadata.RiskFactorConfiguration;
import learning.assignment_insurance.repository.RiskFactorConfigurationRepository;
import learning.assignment_insurance.generated.model.BuildingType;

import learning.assignment_insurance.util.RiskLevel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RiskFactorConfigurationServiceImpl implements RiskFactorConfigurationService {

    private final RiskFactorConfigurationRepository riskRepository;

    public RiskFactorConfigurationServiceImpl(RiskFactorConfigurationRepository riskRepository) {
        this.riskRepository = riskRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RiskFactorConfigurationViewDTO> listAll() {
        return riskRepository.findAll().stream()
                .map(this::mapToView)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RiskFactorConfigurationViewDTO getConfigurationView(Long id) {
        return mapToView(getConfiguration(id));
    }

    @Override
    @Transactional
    public RiskFactorConfigurationViewDTO create(RiskFactorConfigurationCreateDTO dto) {
        validateLevelCombination(dto.getLevel(), dto.getReferenceId(), dto.getBuildingType());

        RiskFactorConfiguration r = new RiskFactorConfiguration();
        r.setLevel(dto.getLevel());
        r.setReferenceId(dto.getReferenceId());
        r.setBuildingType(dto.getBuildingType());
        r.setAdjustmentPercentage(dto.getAdjustmentPercentage());
        r.setActive(Boolean.TRUE.equals(dto.getActive()));

        return mapToView(riskRepository.save(r));
    }

    @Override
    @Transactional
    public RiskFactorConfigurationViewDTO update(Long id, RiskFactorConfigurationUpdateDTO dto) {
        RiskFactorConfiguration r = getConfiguration(id);

        RiskLevel newLevel = dto.getLevel() != null ? dto.getLevel() : r.getLevel();

        if (newLevel == RiskLevel.BUILDING_TYPE) {
            // buildingType required, referenceId must be null
            BuildingType newType = dto.getBuildingType() != null
                    ? dto.getBuildingType()
                    : r.getBuildingType();

            validateLevelCombination(RiskLevel.BUILDING_TYPE, null, newType);

            r.setLevel(RiskLevel.BUILDING_TYPE);
            r.setBuildingType(newType);
            r.setReferenceId(null);
        } else {
            // referenceId required, buildingType MUST be null
            Long newRefId = dto.getReferenceId() != null
                    ? dto.getReferenceId()
                    : r.getReferenceId();

            validateLevelCombination(newLevel, newRefId, null);

            r.setLevel(newLevel);
            r.setReferenceId(newRefId);
            r.setBuildingType(null);
        }

        if (dto.getAdjustmentPercentage() != null) {
            r.setAdjustmentPercentage(dto.getAdjustmentPercentage());
        }
        if (dto.getActive() != null) {
            r.setActive(dto.getActive());
        }

        return mapToView(riskRepository.save(r));
    }

    @Override
    @Transactional
    public RiskFactorConfigurationViewDTO setActive(Long id, boolean active) {
        RiskFactorConfiguration r = getConfiguration(id);
        r.setActive(active);
        return mapToView(riskRepository.save(r));
    }

    private void validateLevelCombination(RiskLevel level, Long referenceId, BuildingType buildingType) {
        if (level == RiskLevel.BUILDING_TYPE) {
            if (buildingType == null) {
                throw new IllegalArgumentException("buildingType is required for BUILDING_TYPE level");
            }
        } else {
            if (referenceId == null) {
                throw new IllegalArgumentException("referenceId is required for " + level + " level");
            }
        }
    }

    @Transactional(readOnly = true)
    @Override
    public RiskFactorConfiguration getConfiguration(Long id) {
        return riskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("RiskFactorConfiguration not found: " + id));
    }

    private RiskFactorConfigurationViewDTO mapToView(RiskFactorConfiguration r) {
        return new RiskFactorConfigurationViewDTO(
                r.getId(),
                r.getLevel(),
                r.getReferenceId(),
                r.getBuildingType(),
                r.getAdjustmentPercentage(),
                r.isActive()
        );
    }
}
