package learning.assignment_insurance.service.user;

import learning.assignment_insurance.dto.user.UserDTO;
import learning.assignment_insurance.model.entity.User;

public interface UserService {

    User getUserById(Long id);
    User updateUser(Long id, UserDTO userDTO);
}
