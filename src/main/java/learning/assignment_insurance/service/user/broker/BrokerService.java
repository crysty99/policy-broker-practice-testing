package learning.assignment_insurance.service.user.broker;

import learning.assignment_insurance.dto.user.broker.BrokerCreateDTO;
import learning.assignment_insurance.dto.user.broker.BrokerUpdateDTO;
import learning.assignment_insurance.dto.user.broker.BrokerViewDTO;
import learning.assignment_insurance.model.entity.user.User;

public interface BrokerService {

    BrokerViewDTO createBroker(BrokerCreateDTO dto);

    BrokerViewDTO updateBroker(Long brokerUserId, BrokerUpdateDTO dto);

    BrokerViewDTO setBrokerStatus(Long brokerUserId, boolean active);

    User getBroker(Long brokerUserId);

    BrokerViewDTO getBrokerView(Long brokerUserId);

    BrokerViewDTO mapToView(User user);

}
