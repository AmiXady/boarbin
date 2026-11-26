package kz.amixady.boarbin.user.repository;

import kz.amixady.boarbin.user.domain.EmailAddress;
import kz.amixady.boarbin.user.domain.User;
import kz.amixady.boarbin.user.domain.exception.UserNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(EmailAddress email);

    Optional<User> findByEmail(EmailAddress email);

    default User getByEmail(EmailAddress email) {
        return findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
    }

}
