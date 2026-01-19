package abs.co.za.repository;

import abs.co.za.domain.Branch;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface IBranchRepository extends JpaRepository<@NonNull Branch, @NonNull String > {

    @Override
    Branch save(Branch branch);

    @Override
    void deleteById(String id);

    @Override
    @NonNull
    Optional<Branch>  findById(String id);

    @Override
    @NonNull
    List<Branch> findAll();

    boolean existsByBranchName(String branchName);
}
