package ADproject.Grievance.Routing.DTO;

import ADproject.Grievance.Routing.Entity.Grievance.Priority;
import ADproject.Grievance.Routing.Entity.GrievanceStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GrievanceDTO {
    private Long id;

    @NotBlank(message = "Citizen email is required")
    private String citizenEmail;

    @NotBlank(message = "Grievance title is required")
    private String title;

    @NotBlank(message = "Grievance description is required")
    private String description;

    private String category;
    private String location;
    private Priority priority;
    private GrievanceStatus status;
    private String attachmentPath;
    private Double routingConfidence;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String assignedDepartmentName;
    private Long assignedDepartmentId;
}

