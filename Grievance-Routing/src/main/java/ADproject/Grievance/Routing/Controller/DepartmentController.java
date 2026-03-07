package ADproject.Grievance.Routing.Controller;

import ADproject.Grievance.Routing.DTO.APIResponse;
import ADproject.Grievance.Routing.DTO.DepartmentDTO;
import ADproject.Grievance.Routing.Entity.Department;
import ADproject.Grievance.Routing.Service.DepartmentService;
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
@RequestMapping("/departments")
@CrossOrigin(origins = "*")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    /**
     * Create a new department
     */
    @PostMapping
    public ResponseEntity<APIResponse<DepartmentDTO>> createDepartment(@Valid @RequestBody DepartmentDTO departmentDTO) {
        try {
            log.info("Creating new department: {}", departmentDTO.getName());
            Department department = departmentService.createDepartment(departmentDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new APIResponse<>(true, "Department created successfully", convertToDTO(department)));
        } catch (Exception e) {
            log.error("Error creating department", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new APIResponse<>(false, "Error creating department: " + e.getMessage()));
        }
    }

    /**
     * Get all active departments
     */
    @GetMapping
    public ResponseEntity<APIResponse<List<DepartmentDTO>>> getActiveDepartments() {
        try {
            List<Department> departments = departmentService.getActiveDepartments();
            List<DepartmentDTO> dtos = departments.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(new APIResponse<>(true, "Departments fetched successfully", dtos));
        } catch (Exception e) {
            log.error("Error fetching departments", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new APIResponse<>(false, "Error fetching departments"));
        }
    }

    /**
     * Get department by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<DepartmentDTO>> getDepartmentById(@PathVariable Long id) {
        try {
            Optional<Department> department = departmentService.getDepartmentById(id);
            if (department.isPresent()) {
                return ResponseEntity.ok(new APIResponse<>(true, "Department found", convertToDTO(department.get())));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new APIResponse<>(false, "Department not found"));
        } catch (Exception e) {
            log.error("Error fetching department", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new APIResponse<>(false, "Error fetching department"));
        }
    }

    /**
     * Update department
     */
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<DepartmentDTO>> updateDepartment(@PathVariable Long id,
                                                                       @Valid @RequestBody DepartmentDTO departmentDTO) {
        try {
            log.info("Updating department: {}", id);
            Department department = departmentService.updateDepartment(id, departmentDTO);
            return ResponseEntity.ok(new APIResponse<>(true, "Department updated successfully", convertToDTO(department)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new APIResponse<>(false, e.getMessage()));
        } catch (Exception e) {
            log.error("Error updating department", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new APIResponse<>(false, "Error updating department: " + e.getMessage()));
        }
    }

    /**
     * Deactivate department
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<String>> deactivateDepartment(@PathVariable Long id) {
        try {
            log.info("Deactivating department: {}", id);
            departmentService.deactivateDepartment(id);
            return ResponseEntity.ok(new APIResponse<>(true, "Department deactivated successfully", ""));
        } catch (Exception e) {
            log.error("Error deactivating department", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new APIResponse<>(false, "Error deactivating department"));
        }
    }

    /**
     * Convert Department entity to DTO
     */
    private DepartmentDTO convertToDTO(Department department) {
        DepartmentDTO dto = new DepartmentDTO();
        dto.setId(department.getId());
        dto.setName(department.getName());
        dto.setDescription(department.getDescription());
        dto.setEmail(department.getEmail());
        dto.setPhoneNumber(department.getPhoneNumber());
        dto.setActive(department.getActive());
        dto.setKeywords(department.getKeywords());
        return dto;
    }
}

