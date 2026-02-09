package learning.assignment_insurance.service.user.broker;

//import learning.assignment_insurance.dto.user.broker.BrokerCreateDTO;
//import learning.assignment_insurance.dto.user.broker.BrokerUpdateDTO;
//import learning.assignment_insurance.dto.user.broker.BrokerViewDTO; old
import learning.assignment_insurance.generated.model.BrokerCreateDTO;
import learning.assignment_insurance.generated.model.BrokerUpdateDTO;
import learning.assignment_insurance.generated.model.BrokerViewDTO;
import learning.assignment_insurance.model.entity.user.User;

public interface BrokerService {

    BrokerViewDTO createBroker(BrokerCreateDTO dto);

    BrokerViewDTO updateBroker(Long brokerUserId, BrokerUpdateDTO dto);

    BrokerViewDTO setBrokerStatus(Long brokerUserId, Boolean active);

    User getBroker(Long brokerUserId);

    BrokerViewDTO getBrokerView(Long brokerUserId);

    BrokerViewDTO mapToView(User user);

}
