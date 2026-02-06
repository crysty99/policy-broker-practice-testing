package learning.assignment_insurance.service.metadata.fee;

import jakarta.persistence.EntityNotFoundException;
import learning.assignment_insurance.dto.metadata.fee.FeeConfigurationCreateDTO;
import learning.assignment_insurance.dto.metadata.fee.FeeConfigurationUpdateDTO;
import learning.assignment_insurance.dto.metadata.fee.FeeConfigurationViewDTO;
import learning.assignment_insurance.model.entity.metadata.FeeConfiguration;
import learning.assignment_insurance.repository.FeeConfigurationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FeeConfigurationServiceImpl implements FeeConfigurationService {

    private final FeeConfigurationRepository feeRepository;

    public FeeConfigurationServiceImpl(FeeConfigurationRepository feeRepository) {
        this.feeRepository = feeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeeConfigurationViewDTO> listAll() {
        return feeRepository.findAll().stream()
                .map(this::mapToView)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public FeeConfigurationViewDTO getConfigurationView(Long id) {
        return mapToView(getConfiguration(id));
    }

    @Override
    @Transactional
    public FeeConfigurationViewDTO create(FeeConfigurationCreateDTO dto) {
        FeeConfiguration f = new FeeConfiguration();
        f.setName(dto.getName().trim());
        f.setType(dto.getType());
        f.setPercentage(dto.getPercentage());
        f.setEffectiveFrom(dto.getEffectiveFrom());
        f.setEffectiveTo(dto.getEffectiveTo());
        f.setActive(Boolean.TRUE.equals(dto.getActive()));

        return mapToView(feeRepository.save(f));
    }

    @Override
    @Transactional
    public FeeConfigurationViewDTO update(Long id, FeeConfigurationUpdateDTO dto) {
        FeeConfiguration f = getConfiguration(id);

        if (dto.getName() != null && !dto.getName().isBlank()) {
            f.setName(dto.getName().trim());
        }
        if (dto.getType() != null) {
            f.setType(dto.getType());
        }
        if (dto.getPercentage() != null) {
            f.setPercentage(dto.getPercentage());
        }
        if (dto.getEffectiveFrom() != null) {
            f.setEffectiveFrom(dto.getEffectiveFrom());
        }
        if (dto.getEffectiveTo() != null) {
            f.setEffectiveTo(dto.getEffectiveTo());
        }
        if (dto.getActive() != null) {
            f.setActive(dto.getActive());
        }

        return mapToView(feeRepository.save(f));
    }

    @Override
    @Transactional
    public FeeConfigurationViewDTO setActive(Long id, boolean active) {
        FeeConfiguration f = getConfiguration(id);
        f.setActive(active);
        return mapToView(feeRepository.save(f));
    }

    @Override
    @Transactional(readOnly = true)
    public FeeConfiguration getConfiguration(Long id) {
        return feeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("FeeConfiguration not found: " + id));
    }

    @Override
    public FeeConfigurationViewDTO mapToView(FeeConfiguration f) {
        return new FeeConfigurationViewDTO(
                f.getId(),
                f.getName(),
                f.getType(),
                f.getPercentage(),
                f.getEffectiveFrom(),
                f.getEffectiveTo(),
                f.isActive()
        );
    }
}
