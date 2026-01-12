package abs.co.za.repository;

import abs.co.za.domain.User;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface IUserRepository extends JpaRepository<@NonNull User, @NonNull String> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
    boolean existsByNationalID(String nationalID);

    @Override
    User save (User user);

    @Override
    void deleteById(String id);

    @Override
    @NonNull
    Optional<User> findById(String id);

    @Override
    @NonNull
    List<User> findAll();
}
