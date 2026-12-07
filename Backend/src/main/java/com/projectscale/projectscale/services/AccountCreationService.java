com.projectscale.projectscale.services;
import com.projectscale.projectscale.entity.User;
import com.projectscale.projectscale.entity.UserRole;
import com.projectscale.projectscale.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class AccountCreationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountCreationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User createAccount(String username, String email, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(UserRole.SECOND_CLASS); // Default role

        return userRepository.save(user);
    }
}