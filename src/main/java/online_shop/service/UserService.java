package online_shop.service;

import jakarta.transaction.Transactional;
import online_shop.Entity.UserEntity;
import online_shop.reposiroty.UserRepository;
import org.springframework.stereotype.Service;
import online_shop.Entity.RoleEntity;
import online_shop.reposiroty.RoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;

@Service
public class UserService {

    private static final ResourceBundle bundle =
            ResourceBundle.getBundle(
                    "messages",
                    Locale.forLanguageTag("fa")
            );

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserEntity> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<UserEntity> getUserById(long id) {
        return userRepository.findById(id);
    }

    public Optional<UserEntity> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // Handles user registration with uniqueness validations
    @Transactional
    public UserEntity registerUser(UserEntity user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException(
                    bundle.getString("user.username.exists")
            );
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException(
                    bundle.getString("user.email.exists"));
        }

        RoleEntity customerRole = roleRepository.findByRoleName("CUSTOMER")
                .orElseThrow(() ->
                        new IllegalStateException(
                                bundle.getString("user.role.not.found.in.database")));

        // Ignore roles potentially sent by the client.
        user.setRoles(new java.util.HashSet<>());
        user.getRoles().add(customerRole);

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    public UserEntity loginUser(String username, String rawPassword) {

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("user.login.failed")));

        boolean passwordIsCorrect = passwordEncoder.matches(
                rawPassword,
                user.getPassword()
        );

        if (!passwordIsCorrect) {
            throw new IllegalArgumentException(
                    bundle.getString("user.login.failed"));
        }

        return user;
    }

    // Update profile info (excluding password and username for safety)
    @Transactional
    public UserEntity updateUserProfile(long id, UserEntity updatedDetails) {
        return userRepository.findById(id).map(existingUser -> {
            existingUser.setFirstName(updatedDetails.getFirstName());
            existingUser.setLastName(updatedDetails.getLastName());
            existingUser.setPhone(updatedDetails.getPhone());
            return userRepository.save(existingUser);
        }).orElse(null);
    }

    public boolean deleteUser(long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return true;
        }
        return false;
    }
}

