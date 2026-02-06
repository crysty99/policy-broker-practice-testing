package learning.assignment_insurance.service.metadata.fee;

import learning.assignment_insurance.dto.metadata.fee.FeeConfigurationCreateDTO;
import learning.assignment_insurance.dto.metadata.fee.FeeConfigurationUpdateDTO;
import learning.assignment_insurance.dto.metadata.fee.FeeConfigurationViewDTO;
import learning.assignment_insurance.model.entity.metadata.FeeConfiguration;

import java.util.List;

public interface FeeConfigurationService {

    List<FeeConfigurationViewDTO> listAll();

    FeeConfigurationViewDTO getConfigurationView(Long id);

    FeeConfigurationViewDTO create(FeeConfigurationCreateDTO dto);

    FeeConfigurationViewDTO update(Long id, FeeConfigurationUpdateDTO dto);

    FeeConfigurationViewDTO setActive(Long id, boolean active);

    FeeConfiguration getConfiguration(Long id);

    FeeConfigurationViewDTO mapToView(FeeConfiguration f);
}
