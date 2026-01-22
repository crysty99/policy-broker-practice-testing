package learning.assignment_insurance.repository;

import learning.assignment_insurance.model.entity.IdentifierChangeRequest;
import learning.assignment_insurance.util.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IdentifierChangeRequestRepository extends JpaRepository<IdentifierChangeRequest, Long>, JpaSpecificationExecutor<IdentifierChangeRequest> {
    List<IdentifierChangeRequest> findByStatus(RequestStatus status);

    @Query("""
   select case when count(r) > 0 then true else false end
   from IdentifierChangeRequest r
   where r.client.id = :clientId
     and r.status = :status
""")
    boolean existsPendingForClient(@Param("clientId") Long clientId, @Param("status") RequestStatus status);
}
