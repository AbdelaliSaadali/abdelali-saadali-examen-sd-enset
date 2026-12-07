package ma.enset.ebank.transfer.query.repositories;

import ma.enset.ebank.transfer.query.entities.BeneficiaryRef;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRefRepository extends JpaRepository<BeneficiaryRef, String> {
}
