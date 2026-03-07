package ADproject.Grievance.Routing.Repository;

import ADproject.Grievance.Routing.Entity.GrievanceStatusLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GrievanceStatusLogRepository extends JpaRepository<GrievanceStatusLog, Long> {
    List<GrievanceStatusLog> findByGrievanceIdOrderByTimestampDesc(Long grievanceId);
}

