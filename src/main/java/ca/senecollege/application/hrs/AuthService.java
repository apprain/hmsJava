package ca.senecollege.application.hrs;

import org.mindrot.jbcrypt.BCrypt;

import java.util.List;
import java.util.Optional;

/**
 * Authentication service backed by the database.
 * Passwords are stored as BCrypt hashes.
 */
public class AuthService {

    private final UserRepository userRepository;

    public AuthService() {
        this(new JpaUserRepository());
        seedDefaultUsersIfEmpty();
    }

    // For testing / DI
    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Authenticate a user by username and plain-text password.
     * Returns Optional<UserAccount> if authentication succeeds, otherwise Optional.empty().
     */
    public Optional<UserAccount> authenticate(String username, String passwordPlain) {
        Optional<UserAccount> optUser = userRepository.findByUsername(username);
        if (optUser.isEmpty()) {
            return Optional.empty();
        }

        UserAccount user = optUser.get();
        if (BCrypt.checkpw(passwordPlain, user.getPasswordHash())) {
            return Optional.of(user);
        }

        return Optional.empty();
    }

    /**
     * Create a new user with a BCrypt-hashed password.
     */
    public UserAccount createUser(String username, String passwordPlain, String role) {
        String hash = BCrypt.hashpw(passwordPlain, BCrypt.gensalt(10));
        UserAccount user = new UserAccount(username, hash, role);
        return userRepository.save(user);
    }

    /**
     * Only for first launch: seed default accounts if table is empty.
     */
    private void seedDefaultUsersIfEmpty() {
        List<UserAccount> all = userRepository.findAll();
        if (!all.isEmpty()) {
            return;
        }

        // Default demo users: passwords match your old in-memory ones
        createUser("admin", "admin123", "ADMIN");
        createUser("manager", "manager123", "MANAGER");
    }
}
