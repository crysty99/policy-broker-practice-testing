package learning.assignment_insurance.service.user.broker;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
//import learning.assignment_insurance.dto.user.broker.BrokerCreateDTO;
//import learning.assignment_insurance.dto.user.broker.BrokerUpdateDTO;
//import learning.assignment_insurance.dto.user.broker.BrokerViewDTO;
import learning.assignment_insurance.generated.model.BrokerCreateDTO;
import learning.assignment_insurance.generated.model.BrokerStatus;
import learning.assignment_insurance.generated.model.BrokerUpdateDTO;
import learning.assignment_insurance.generated.model.BrokerViewDTO;
import learning.assignment_insurance.model.entity.user.User;
import learning.assignment_insurance.repository.UserRepository;
//import learning.assignment_insurance.util.BrokerStatus;
import learning.assignment_insurance.util.Roles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class BrokerServiceImpl implements BrokerService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public BrokerServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public BrokerViewDTO createBroker(BrokerCreateDTO dto) {
        if (userRepository.existsUserByUsername(dto.getUsername())) {
            throw new EntityExistsException("Username already exists: " + dto.getUsername());
        }
        if (dto.getEmail() != null && userRepository.existsByEmail(dto.getEmail())) {
            throw new EntityExistsException("Email already exists: " + dto.getEmail());
        }
        if (userRepository.existsByBrokerCode(dto.getBrokerCode())) {
            throw new EntityExistsException("Broker code already exists: " + dto.getBrokerCode());
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEmail(dto.getEmail());

        if (user.getRoles() == null) user.setRoles(new HashSet<>());
        user.getRoles().add(Roles.ROLE_BROKER);

        user.setBrokerCode(dto.getBrokerCode());
        user.setBrokerName(dto.getBrokerName());
        user.setBrokerPhone(dto.getBrokerPhone());
        user.setBrokerStatus(dto.getBrokerStatus());
        user.setBrokerCommissionPercentage(dto.getBrokerCommissionPercentage());

        return mapToView(userRepository.save(user));
    }

    @Override
    @Transactional
    public BrokerViewDTO updateBroker(Long brokerUserId, BrokerUpdateDTO dto) {
        User broker = getBroker(brokerUserId);

        if (dto.getEmail().isPresent() && !dto.getEmail().get().equals(broker.getEmail())
                && userRepository.existsByEmail(dto.getEmail().get())) {
            throw new EntityExistsException("Email already exists: " + dto.getEmail().get());
        }

        if (dto.getBrokerName().isPresent()) {
            broker.setBrokerName(dto.getBrokerName().get());
        }
        if (dto.getBrokerPhone().isPresent()) {
            broker.setBrokerPhone(dto.getBrokerPhone().get());
        }
        if (dto.getEmail().isPresent()) {
            broker.setEmail(dto.getEmail().get());
        }
        if (dto.getBrokerCommissionPercentage().isPresent()) {
            broker.setBrokerCommissionPercentage(dto.getBrokerCommissionPercentage().get());
        }
        if (dto.getBrokerStatus() != null) {
            broker.setBrokerStatus(dto.getBrokerStatus());
        }

        return mapToView(userRepository.save(broker));
    }

    @Override
    @Transactional
    public BrokerViewDTO setBrokerStatus(Long brokerUserId, Boolean active) {
        User broker = getBroker(brokerUserId);
        broker.setBrokerStatus(active ? BrokerStatus.ACTIVE : BrokerStatus.INACTIVE);
        return mapToView(userRepository.save(broker));
    }

    @Override
    @Transactional(readOnly = true)
    public BrokerViewDTO getBrokerView(Long brokerUserId) {
        return mapToView(getBroker(brokerUserId));
    }

    @Override
    public User getBroker(Long id) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));

        boolean isBroker = u.getRoles() != null && u.getRoles().contains(Roles.ROLE_BROKER);
        if (!isBroker) {
            throw new IllegalStateException("User is not a broker: " + id);
        }
        return u;
    }

    @Override
    public BrokerViewDTO mapToView(User u) {
        return new BrokerViewDTO()
                .id(u.getId())
                .username(u.getUsername())
                .email(u.getEmail())
                .brokerCode(u.getBrokerCode())
                .brokerName(u.getBrokerName())
                .brokerPhone(u.getBrokerPhone())
                .brokerStatus(u.getBrokerStatus())
                .brokerCommissionPercentage(u.getBrokerCommissionPercentage());
    }
}
