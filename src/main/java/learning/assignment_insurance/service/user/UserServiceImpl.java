package learning.assignment_insurance.service.user;

import learning.assignment_insurance.dto.UserDTO;
import learning.assignment_insurance.exceptions.ResourceNotFoundException;
import learning.assignment_insurance.model.entity.User;
import learning.assignment_insurance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getUserById(Long id) {
        return userRepository.getUserById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User updateUser(Long id, UserDTO userDTO) {
        User user = getUserById(id);
        user.setEmail(userDTO.email);
        user.setRoles(userDTO.roles);
        return userRepository.save(user);
    }


}
