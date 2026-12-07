package ma.enset.ebank.beneficiary.query.repositories;

import ma.enset.ebank.beneficiary.query.entities.Beneficiary;
import ma.enset.ebank.common.enums.PersonType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, String> {
    @Query("select b from Beneficiary b where lower(b.firstName) like lower(:kw) or lower(b.lastName) like lower(:kw) or b.rib like :kw")
    List<Beneficiary> search(@Param("kw") String keyword);

    List<Beneficiary> findByPersonType(PersonType personType);
}
