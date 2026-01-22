package learning.assignment_insurance.dto.user;

import learning.assignment_insurance.util.Roles;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSearchDTO {
    public String username;
    public String email;
    public Set<Roles> roles;
}
