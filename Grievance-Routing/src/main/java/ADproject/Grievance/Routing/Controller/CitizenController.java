package ADproject.Grievance.Routing.Controller;

import ADproject.Grievance.Routing.DTO.APIResponse;
import ADproject.Grievance.Routing.DTO.CitizenDTO;
import ADproject.Grievance.Routing.Entity.Citizen;
import ADproject.Grievance.Routing.Service.CitizenService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/citizens")
@CrossOrigin(origins = "*")
public class CitizenController {

    @Autowired
    private CitizenService citizenService;

    /**
     * Register a new citizen
     */
    @PostMapping("/register")
    public ResponseEntity<APIResponse<CitizenDTO>> registerCitizen(@Valid @RequestBody CitizenDTO citizenDTO) {
        try {
            log.info("Registering citizen: {}", citizenDTO.getEmail());
            Citizen citizen = citizenService.registerCitizen(citizenDTO);
            CitizenDTO savedDTO = convertToDTO(citizen);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new APIResponse<>(true, "Citizen registered successfully", savedDTO));
        } catch (Exception e) {
            log.error("Error registering citizen", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new APIResponse<>(false, "Error registering citizen: " + e.getMessage()));
        }
    }

    /**
     * Get citizen by email
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<APIResponse<CitizenDTO>> getCitizenByEmail(@PathVariable String email) {
        try {
            Optional<Citizen> citizen = citizenService.getCitizenByEmail(email);
            if (citizen.isPresent()) {
                return ResponseEntity.ok(new APIResponse<>(true, "Citizen found", convertToDTO(citizen.get())));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new APIResponse<>(false, "Citizen not found"));
        } catch (Exception e) {
            log.error("Error fetching citizen", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new APIResponse<>(false, "Error fetching citizen"));
        }
    }

    /**
     * Get citizen by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<CitizenDTO>> getCitizenById(@PathVariable Long id) {
        try {
            Optional<Citizen> citizen = citizenService.getCitizenById(id);
            if (citizen.isPresent()) {
                return ResponseEntity.ok(new APIResponse<>(true, "Citizen found", convertToDTO(citizen.get())));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new APIResponse<>(false, "Citizen not found"));
        } catch (Exception e) {
            log.error("Error fetching citizen", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new APIResponse<>(false, "Error fetching citizen"));
        }
    }

    /**
     * Convert Citizen entity to DTO
     */
    private CitizenDTO convertToDTO(Citizen citizen) {
        CitizenDTO dto = new CitizenDTO();
        dto.setId(citizen.getId());
        dto.setName(citizen.getName());
        dto.setEmail(citizen.getEmail());
        dto.setPhoneNumber(citizen.getPhoneNumber());
        dto.setAddress(citizen.getAddress());
        dto.setDistrict(citizen.getDistrict());
        dto.setCity(citizen.getCity());
        return dto;
    }
}

