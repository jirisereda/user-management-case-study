package cz.vig.usermanagement.service;

import java.util.List;
import java.util.Locale;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.vig.usermanagement.domain.User;
import cz.vig.usermanagement.domain.UserRepository;

@Service
@Transactional
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return repository.findAll(Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    public User create(String name, String email) {
        email = normalizeEmail(email);
        if (repository.existsByEmail(email)) {
            throw new DuplicateEmailException(email);
        }
        // A concurrent insert of the same email is still caught by the unique constraint (-> 409).
        return repository.save(new User(name, email));
    }

    /**
     * Renames the user. {@code email} may be null; if given it must match the stored email.
     * {@code version} is the version the client based its edit on.
     */
    public User update(Long id, String name, String email, Long version) {
        User user = findById(id);
        // Hibernate only checks the version of the entity it loaded itself, so the version the
        // client based its edit on has to be compared explicitly.
        if (!user.getVersion().equals(version)) {
            throw new OptimisticLockingFailureException(
                    "User " + id + " was modified by someone else, reload and try again");
        }
        if (email != null && !normalizeEmail(email).equals(user.getEmail())) {
            throw new EmailChangeNotAllowedException();
        }
        user.rename(name);
        return user;
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private static String normalizeEmail(String email) {
        return email.toLowerCase(Locale.ROOT);
    }
}
