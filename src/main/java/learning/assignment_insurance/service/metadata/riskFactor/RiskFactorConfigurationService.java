package learning.assignment_insurance.service.metadata.riskFactor;

import learning.assignment_insurance.dto.metadata.riskFactor.RiskFactorConfigurationCreateDTO;
import learning.assignment_insurance.dto.metadata.riskFactor.RiskFactorConfigurationUpdateDTO;
import learning.assignment_insurance.dto.metadata.riskFactor.RiskFactorConfigurationViewDTO;
import learning.assignment_insurance.model.entity.metadata.RiskFactorConfiguration;

import java.util.List;

public interface RiskFactorConfigurationService {

    List<RiskFactorConfigurationViewDTO> listAll();

    RiskFactorConfigurationViewDTO getConfigurationView(Long id);

    RiskFactorConfigurationViewDTO create(RiskFactorConfigurationCreateDTO dto);

    RiskFactorConfigurationViewDTO update(Long id, RiskFactorConfigurationUpdateDTO dto);

    RiskFactorConfigurationViewDTO setActive(Long id, boolean active);

    RiskFactorConfiguration getConfiguration(Long id);
}
