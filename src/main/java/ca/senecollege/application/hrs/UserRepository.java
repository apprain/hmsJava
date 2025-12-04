package ca.senecollege.application.hrs;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    Optional<UserAccount> findByUsername(String username);

    UserAccount save(UserAccount user);

    List<UserAccount> findAll();
}
