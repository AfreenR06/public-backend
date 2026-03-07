package ADproject.Grievance.Routing.Service;

import ADproject.Grievance.Routing.DTO.CitizenDTO;
import ADproject.Grievance.Routing.Entity.Citizen;
import ADproject.Grievance.Routing.Repository.CitizenRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Transactional
public class CitizenService {

    @Autowired
    private CitizenRepository citizenRepository;

    /**
     * Register or get existing citizen
     */
    public Citizen registerCitizen(CitizenDTO citizenDTO) {
        Optional<Citizen> existingCitizen = citizenRepository.findByEmail(citizenDTO.getEmail());

        if (existingCitizen.isPresent()) {
            log.info("Citizen already exists with email: {}", citizenDTO.getEmail());
            return updateCitizen(existingCitizen.get(), citizenDTO);
        }

        Citizen citizen = new Citizen();
        citizen.setName(citizenDTO.getName());
        citizen.setEmail(citizenDTO.getEmail());
        citizen.setPhoneNumber(citizenDTO.getPhoneNumber());
        citizen.setAddress(citizenDTO.getAddress());
        citizen.setDistrict(citizenDTO.getDistrict());
        citizen.setCity(citizenDTO.getCity());
        citizen.setCreatedAt(LocalDateTime.now());
        citizen.setUpdatedAt(LocalDateTime.now());

        Citizen savedCitizen = citizenRepository.save(citizen);
        log.info("Citizen registered successfully: {}", savedCitizen.getEmail());
        return savedCitizen;
    }

    /**
     * Update citizen information
     */
    private Citizen updateCitizen(Citizen citizen, CitizenDTO citizenDTO) {
        citizen.setName(citizenDTO.getName());
        citizen.setPhoneNumber(citizenDTO.getPhoneNumber());
        citizen.setAddress(citizenDTO.getAddress());
        citizen.setDistrict(citizenDTO.getDistrict());
        citizen.setCity(citizenDTO.getCity());
        citizen.setUpdatedAt(LocalDateTime.now());

        Citizen updated = citizenRepository.save(citizen);
        log.info("Citizen information updated: {}", updated.getEmail());
        return updated;
    }

    /**
     * Get citizen by email
     */
    public Optional<Citizen> getCitizenByEmail(String email) {
        return citizenRepository.findByEmail(email);
    }

    /**
     * Get citizen by ID
     */
    public Optional<Citizen> getCitizenById(Long id) {
        return citizenRepository.findById(id);
    }

    /**
     * Get all citizens
     */
    public List<Citizen> getAllCitizens() {
        return citizenRepository.findAll();
    }

    /**
     * Check if citizen exists
     */
    public boolean citizenExists(String email) {
        return citizenRepository.existsByEmail(email);
    }
}

