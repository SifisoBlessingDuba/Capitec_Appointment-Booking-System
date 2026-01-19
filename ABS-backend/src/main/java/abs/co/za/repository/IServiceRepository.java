package abs.co.za.repository;

import abs.co.za.domain.Service;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface IServiceRepository extends JpaRepository<@NonNull Service, @NonNull String> {

    @Override
    Service save(Service service);

    @Override
    void deleteById(String id);

    @Override
    @NonNull
    Optional<Service> findById(String id);

    @Override
    @NonNull
    List<Service> findAll();

    boolean existsByName(String name);
}
