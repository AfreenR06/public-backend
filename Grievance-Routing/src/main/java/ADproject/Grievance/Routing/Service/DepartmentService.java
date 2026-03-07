package ADproject.Grievance.Routing.Service;

import ADproject.Grievance.Routing.DTO.DepartmentDTO;
import ADproject.Grievance.Routing.Entity.Department;
import ADproject.Grievance.Routing.Repository.DepartmentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Transactional
public class DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    /**
     * Create a new department
     */
    public Department createDepartment(DepartmentDTO departmentDTO) {
        Department department = new Department();
        department.setName(departmentDTO.getName());
        department.setDescription(departmentDTO.getDescription());
        department.setEmail(departmentDTO.getEmail());
        department.setPhoneNumber(departmentDTO.getPhoneNumber());
        department.setKeywords(departmentDTO.getKeywords());
        department.setActive(true);

        Department savedDepartment = departmentRepository.save(department);
        log.info("Department created: {}", savedDepartment.getName());
        return savedDepartment;
    }

    /**
     * Update an existing department
     */
    public Department updateDepartment(Long id, DepartmentDTO departmentDTO) {
        Optional<Department> department = departmentRepository.findById(id);
        if (department.isEmpty()) {
            log.warn("Department not found with id: {}", id);
            throw new IllegalArgumentException("Department not found");
        }

        Department dept = department.get();
        dept.setDescription(departmentDTO.getDescription());
        dept.setEmail(departmentDTO.getEmail());
        dept.setPhoneNumber(departmentDTO.getPhoneNumber());
        dept.setKeywords(departmentDTO.getKeywords());
        dept.setActive(departmentDTO.getActive() != null ? departmentDTO.getActive() : true);

        Department updated = departmentRepository.save(dept);
        log.info("Department updated: {}", updated.getName());
        return updated;
    }

    /**
     * Get department by ID
     */
    public Optional<Department> getDepartmentById(Long id) {
        return departmentRepository.findById(id);
    }

    /**
     * Get department by name
     */
    public Optional<Department> getDepartmentByName(String name) {
        return departmentRepository.findByName(name);
    }

    /**
     * Get all active departments
     */
    public List<Department> getActiveDepartments() {
        return departmentRepository.findByActiveTrue();
    }

    /**
     * Get all departments
     */
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    /**
     * Deactivate a department
     */
    public void deactivateDepartment(Long id) {
        Optional<Department> department = departmentRepository.findById(id);
        if (department.isPresent()) {
            Department dept = department.get();
            dept.setActive(false);
            departmentRepository.save(dept);
            log.info("Department deactivated: {}", dept.getName());
        }
    }
}

