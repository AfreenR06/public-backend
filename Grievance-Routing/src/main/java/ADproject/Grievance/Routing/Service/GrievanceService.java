package ADproject.Grievance.Routing.Service;

import ADproject.Grievance.Routing.DTO.GrievanceDTO;
import ADproject.Grievance.Routing.Entity.Citizen;
import ADproject.Grievance.Routing.Entity.Department;
import ADproject.Grievance.Routing.Entity.Grievance;
import ADproject.Grievance.Routing.Entity.GrievanceStatus;
import ADproject.Grievance.Routing.Entity.GrievanceStatusLog;
import ADproject.Grievance.Routing.ML.GrievanceRouter;
import ADproject.Grievance.Routing.Repository.CitizenRepository;
import ADproject.Grievance.Routing.Repository.GrievanceRepository;
import ADproject.Grievance.Routing.Repository.GrievanceStatusLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class GrievanceService {

    @Autowired
    private GrievanceRepository grievanceRepository;

    @Autowired
    private CitizenRepository citizenRepository;

    @Autowired
    private CitizenService citizenService;

    @Autowired
    private GrievanceRouter grievanceRouter;

    @Autowired
    private GrievanceStatusLogRepository statusLogRepository;

    /**
     * Register a new grievance and route it intelligently
     */
    public Grievance registerGrievance(GrievanceDTO grievanceDTO) {
        log.info("Registering new grievance for citizen: {}", grievanceDTO.getCitizenEmail());

        // Get or create citizen
        Optional<Citizen> citizen = citizenRepository.findByEmail(grievanceDTO.getCitizenEmail());
        if (citizen.isEmpty()) {
            throw new IllegalArgumentException("Citizen not found. Please register first.");
        }

        Citizen existingCitizen = citizen.get();

        // Create grievance entity
        Grievance grievance = new Grievance();
        grievance.setCitizen(existingCitizen);
        grievance.setTitle(grievanceDTO.getTitle());
        grievance.setDescription(grievanceDTO.getDescription());
        grievance.setCategory(grievanceDTO.getCategory());
        grievance.setLocation(grievanceDTO.getLocation());
        grievance.setPriority(grievanceDTO.getPriority() != null ?
                grievanceDTO.getPriority() : Grievance.Priority.MEDIUM);
        grievance.setStatus(GrievanceStatus.REGISTERED);
        grievance.setAttachmentPath(grievanceDTO.getAttachmentPath());
        grievance.setCreatedAt(LocalDateTime.now());
        grievance.setUpdatedAt(LocalDateTime.now());

        // Intelligently route the grievance
        GrievanceRouter.RoutingResult routingResult = grievanceRouter.routeGrievance(
                grievanceDTO.getTitle(),
                grievanceDTO.getDescription()
        );

        grievance.setAssignedDepartment(routingResult.department);
        grievance.setRoutingConfidence(routingResult.confidence);

        // Save grievance
        Grievance savedGrievance = grievanceRepository.save(grievance);

        // Create initial status log
        GrievanceStatusLog statusLog = new GrievanceStatusLog();
        statusLog.setGrievance(savedGrievance);
        statusLog.setStatus(GrievanceStatus.REGISTERED);
        statusLog.setRemarks("Grievance registered and routed to: " + routingResult.department.getName()
                + ". Routing Reason: " + routingResult.reason);
        statusLog.setUpdatedBy("SYSTEM");
        statusLog.setTimestamp(LocalDateTime.now());
        statusLogRepository.save(statusLog);

        // Transition to ASSIGNED status
        updateGrievanceStatus(savedGrievance.getId(), GrievanceStatus.ASSIGNED,
                "Routed to " + routingResult.department.getName(), "SYSTEM");

        log.info("Grievance registered successfully with ID: {} and routed to: {}",
                savedGrievance.getId(), routingResult.department.getName());

        return savedGrievance;
    }

    /**
     * Get grievance by ID
     */
    public Optional<Grievance> getGrievanceById(Long id) {
        return grievanceRepository.findById(id);
    }

    /**
     * Get grievances by citizen email
     */
    public List<Grievance> getGrievancesByCitizen(String email) {
        return grievanceRepository.findByCitizenEmail(email);
    }

    /**
     * Get grievances by department
     */
    public List<Grievance> getGrievancesByDepartment(Long departmentId) {
        return grievanceRepository.findByAssignedDepartmentIdOrderByCreatedAtDesc(departmentId);
    }

    /**
     * Update grievance status
     */
    public Grievance updateGrievanceStatus(Long grievanceId, GrievanceStatus newStatus,
                                          String remarks, String updatedBy) {
        Optional<Grievance> grievance = grievanceRepository.findById(grievanceId);
        if (grievance.isEmpty()) {
            throw new IllegalArgumentException("Grievance not found");
        }

        Grievance gr = grievance.get();
        GrievanceStatus oldStatus = gr.getStatus();
        gr.setStatus(newStatus);
        gr.setUpdatedAt(LocalDateTime.now());

        Grievance updated = grievanceRepository.save(gr);

        // Create status log entry
        GrievanceStatusLog statusLog = new GrievanceStatusLog();
        statusLog.setGrievance(updated);
        statusLog.setStatus(newStatus);
        statusLog.setRemarks(remarks);
        statusLog.setUpdatedBy(updatedBy);
        statusLog.setTimestamp(LocalDateTime.now());
        statusLogRepository.save(statusLog);

        log.info("Grievance {} status updated from {} to {}", grievanceId, oldStatus, newStatus);
        return updated;
    }

    /**
     * Get grievance status history
     */
    public List<GrievanceStatusLog> getGrievanceStatusHistory(Long grievanceId) {
        return statusLogRepository.findByGrievanceIdOrderByTimestampDesc(grievanceId);
    }

    /**
     * Reassign grievance to different department
     */
    public Grievance reassignGrievance(Long grievanceId, Long newDepartmentId, String reason, String reassignedBy) {
        Optional<Grievance> grievance = grievanceRepository.findById(grievanceId);
        if (grievance.isEmpty()) {
            throw new IllegalArgumentException("Grievance not found");
        }

        Grievance gr = grievance.get();
        Department oldDepartment = gr.getAssignedDepartment();

        // Assuming you have a DepartmentService or you can fetch it directly
        Optional<Department> newDepartment = Optional.empty(); // This should be fetched from DepartmentRepository
        // For now, we'll assume it's passed properly

        log.info("Grievance {} reassigned from {} to {}", grievanceId,
                oldDepartment.getName(), newDepartment.isPresent() ? newDepartment.get().getName() : "UNKNOWN");

        return updateGrievanceStatus(grievanceId, GrievanceStatus.ASSIGNED,
                "Reassigned from " + oldDepartment.getName() + ". Reason: " + reason, reassignedBy);
    }

    /**
     * Get all grievances by status
     */
    public List<Grievance> getGrievancesByStatus(GrievanceStatus status) {
        return grievanceRepository.findByStatus(status);
    }

    /**
     * Convert Grievance to DTO
     */
    public GrievanceDTO convertToDTO(Grievance grievance) {
        GrievanceDTO dto = new GrievanceDTO();
        dto.setId(grievance.getId());
        dto.setCitizenEmail(grievance.getCitizen().getEmail());
        dto.setTitle(grievance.getTitle());
        dto.setDescription(grievance.getDescription());
        dto.setCategory(grievance.getCategory());
        dto.setLocation(grievance.getLocation());
        dto.setPriority(grievance.getPriority());
        dto.setStatus(grievance.getStatus());
        dto.setAttachmentPath(grievance.getAttachmentPath());
        dto.setRoutingConfidence(grievance.getRoutingConfidence());
        dto.setCreatedAt(grievance.getCreatedAt());
        dto.setUpdatedAt(grievance.getUpdatedAt());
        if (grievance.getAssignedDepartment() != null) {
            dto.setAssignedDepartmentId(grievance.getAssignedDepartment().getId());
            dto.setAssignedDepartmentName(grievance.getAssignedDepartment().getName());
        }
        return dto;
    }

    /**
     * Get all pending grievances (not resolved/closed)
     */
    public List<Grievance> getPendingGrievances() {
        return grievanceRepository.findAll().stream()
                .filter(g -> g.getStatus() != GrievanceStatus.RESOLVED &&
                        g.getStatus() != GrievanceStatus.CLOSED)
                .collect(Collectors.toList());
    }
}

