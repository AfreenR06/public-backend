package ADproject.Grievance.Routing.Controller;

import ADproject.Grievance.Routing.DTO.APIResponse;
import ADproject.Grievance.Routing.DTO.GrievanceDTO;
import ADproject.Grievance.Routing.Entity.Grievance;
import ADproject.Grievance.Routing.Entity.GrievanceStatus;
import ADproject.Grievance.Routing.Entity.GrievanceStatusLog;
import ADproject.Grievance.Routing.Service.GrievanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/grievances")
@CrossOrigin(origins = "*")
public class GrievanceController {

    @Autowired
    private GrievanceService grievanceService;

    /**
     * Register a new grievance (POST /api/grievances/register)
     */
    @PostMapping("/register")
    public ResponseEntity<APIResponse<GrievanceDTO>> registerGrievance(@Valid @RequestBody GrievanceDTO grievanceDTO) {
        try {
            log.info("Registering new grievance for citizen: {}", grievanceDTO.getCitizenEmail());
            Grievance grievance = grievanceService.registerGrievance(grievanceDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new APIResponse<>(true, "Grievance registered and routed successfully",
                            grievanceService.convertToDTO(grievance)));
        } catch (IllegalArgumentException e) {
            log.warn("Invalid grievance registration: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new APIResponse<>(false, e.getMessage()));
        } catch (Exception e) {
            log.error("Error registering grievance", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new APIResponse<>(false, "Error registering grievance: " + e.getMessage()));
        }
    }

    /**
     * Get grievance by ID (GET /api/grievances/{id})
     */
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<GrievanceDTO>> getGrievanceById(@PathVariable Long id) {
        try {
            Optional<Grievance> grievance = grievanceService.getGrievanceById(id);
            if (grievance.isPresent()) {
                return ResponseEntity.ok(new APIResponse<>(true, "Grievance found",
                        grievanceService.convertToDTO(grievance.get())));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new APIResponse<>(false, "Grievance not found"));
        } catch (Exception e) {
            log.error("Error fetching grievance", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new APIResponse<>(false, "Error fetching grievance"));
        }
    }

    /**
     * Get all grievances by citizen email (GET /api/grievances/by-user/{email})
     */
    @GetMapping("/by-user/{email}")
    public ResponseEntity<APIResponse<List<GrievanceDTO>>> getGrievancesByUser(@PathVariable String email) {
        try {
            List<Grievance> grievances = grievanceService.getGrievancesByCitizen(email);
            List<GrievanceDTO> dtos = grievances.stream()
                    .map(grievanceService::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(new APIResponse<>(true, "Grievances fetched successfully", dtos));
        } catch (Exception e) {
            log.error("Error fetching grievances for user", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new APIResponse<>(false, "Error fetching grievances"));
        }
    }

    /**
     * Get all grievances assigned to a department (GET /api/grievances/by-department/{departmentId})
     */
    @GetMapping("/by-department/{departmentId}")
    public ResponseEntity<APIResponse<List<GrievanceDTO>>> getGrievancesByDepartment(@PathVariable Long departmentId) {
        try {
            List<Grievance> grievances = grievanceService.getGrievancesByDepartment(departmentId);
            List<GrievanceDTO> dtos = grievances.stream()
                    .map(grievanceService::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(new APIResponse<>(true, "Grievances fetched successfully", dtos));
        } catch (Exception e) {
            log.error("Error fetching grievances for department", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new APIResponse<>(false, "Error fetching grievances"));
        }
    }

    /**
     * Update grievance status (PUT /api/grievances/update-status)
     */
    @PutMapping("/update-status")
    public ResponseEntity<APIResponse<GrievanceDTO>> updateGrievanceStatus(
            @RequestParam Long grievanceId,
            @RequestParam GrievanceStatus status,
            @RequestParam(required = false, defaultValue = "") String remarks,
            @RequestParam(required = false, defaultValue = "SYSTEM") String updatedBy) {
        try {
            log.info("Updating grievance {} status to: {}", grievanceId, status);
            Grievance grievance = grievanceService.updateGrievanceStatus(grievanceId, status, remarks, updatedBy);
            return ResponseEntity.ok(new APIResponse<>(true, "Grievance status updated successfully",
                    grievanceService.convertToDTO(grievance)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new APIResponse<>(false, e.getMessage()));
        } catch (Exception e) {
            log.error("Error updating grievance status", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new APIResponse<>(false, "Error updating grievance status"));
        }
    }

    /**
     * Get grievance status history
     */
    @GetMapping("/{id}/status-history")
    public ResponseEntity<APIResponse<List<GrievanceStatusLog>>> getStatusHistory(@PathVariable Long id) {
        try {
            List<GrievanceStatusLog> logs = grievanceService.getGrievanceStatusHistory(id);
            return ResponseEntity.ok(new APIResponse<>(true, "Status history fetched successfully", logs));
        } catch (Exception e) {
            log.error("Error fetching status history", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new APIResponse<>(false, "Error fetching status history"));
        }
    }

    /**
     * Get all pending grievances
     */
    @GetMapping("/status/pending")
    public ResponseEntity<APIResponse<List<GrievanceDTO>>> getPendingGrievances() {
        try {
            List<Grievance> grievances = grievanceService.getPendingGrievances();
            List<GrievanceDTO> dtos = grievances.stream()
                    .map(grievanceService::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(new APIResponse<>(true, "Pending grievances fetched successfully", dtos));
        } catch (Exception e) {
            log.error("Error fetching pending grievances", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new APIResponse<>(false, "Error fetching pending grievances"));
        }
    }
}

