package ADproject.Grievance.Routing.Repository;

import ADproject.Grievance.Routing.Entity.Grievance;
import ADproject.Grievance.Routing.Entity.GrievanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GrievanceRepository extends JpaRepository<Grievance, Long> {
    List<Grievance> findByCitizenEmail(String email);
    List<Grievance> findByAssignedDepartmentId(Long departmentId);
    List<Grievance> findByStatus(GrievanceStatus status);
    List<Grievance> findByAssignedDepartmentIdOrderByCreatedAtDesc(Long departmentId);

    @Query("SELECT g FROM Grievance g WHERE g.citizen.email = ?1 AND g.status = ?2")
    List<Grievance> findByEmailAndStatus(String email, GrievanceStatus status);
}

