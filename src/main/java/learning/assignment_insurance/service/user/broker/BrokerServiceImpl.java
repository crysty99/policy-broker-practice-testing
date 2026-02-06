package learning.assignment_insurance.service.user.broker;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import learning.assignment_insurance.dto.user.broker.BrokerCreateDTO;
import learning.assignment_insurance.dto.user.broker.BrokerUpdateDTO;
import learning.assignment_insurance.dto.user.broker.BrokerViewDTO;
import learning.assignment_insurance.model.entity.user.User;
import learning.assignment_insurance.repository.UserRepository;
import learning.assignment_insurance.util.BrokerStatus;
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

        User u = new User();
        u.setUsername(dto.getUsername());
        u.setPassword(passwordEncoder.encode(dto.getPassword()));
        u.setEmail(dto.getEmail());

        if (u.getRoles() == null) u.setRoles(new HashSet<>());
        u.getRoles().add(Roles.ROLE_BROKER);

        u.setBrokerCode(dto.getBrokerCode());
        u.setBrokerName(dto.getBrokerName());
        u.setBrokerPhone(dto.getBrokerPhone());
        u.setBrokerStatus(dto.getBrokerStatus());
        u.setBrokerCommissionPercentage(dto.getBrokerCommissionPercentage());

        return mapToView(userRepository.save(u));
    }

    @Override
    @Transactional
    public BrokerViewDTO updateBroker(Long brokerUserId, BrokerUpdateDTO dto) {
        User broker = getBroker(brokerUserId);

        if (dto.getEmail() != null && !dto.getEmail().equals(broker.getEmail())
                && userRepository.existsByEmail(dto.getEmail())) {
            throw new EntityExistsException("Email already exists: " + dto.getEmail());
        }

        if (dto.getBrokerName() != null && !dto.getBrokerName().isBlank()) {
            broker.setBrokerName(dto.getBrokerName());
        }
        if (dto.getBrokerPhone() != null) {
            broker.setBrokerPhone(dto.getBrokerPhone());
        }
        if (dto.getEmail() != null) {
            broker.setEmail(dto.getEmail());
        }
        if (dto.getBrokerCommissionPercentage() != null) {
            broker.setBrokerCommissionPercentage(dto.getBrokerCommissionPercentage());
        }
        if (dto.getBrokerStatus() != null) {
            broker.setBrokerStatus(dto.getBrokerStatus());
        }

        return mapToView(userRepository.save(broker));
    }

    @Override
    @Transactional
    public BrokerViewDTO setBrokerStatus(Long brokerUserId, boolean active) {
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
        return new BrokerViewDTO(
                u.getId(),
                u.getUsername(),
                u.getEmail(),
                u.getBrokerCode(),
                u.getBrokerName(),
                u.getBrokerPhone(),
                u.getBrokerStatus(),
                u.getBrokerCommissionPercentage()
        );
    }
}
