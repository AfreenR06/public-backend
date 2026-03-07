package ADproject.Grievance.Routing.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "departments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Department name is required")
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 300)
    private String description;

    @Column(length = 100)
    private String email;

    @Column(length = 15)
    private String phoneNumber;

    @Column(nullable = false)
    private Boolean active = true;

    // Keywords that help identify which grievances should be routed to this department
    @Column(length = 1000)
    private String keywords;

    // One Department can have many Grievances
    @OneToMany(mappedBy = "assignedDepartment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Grievance> grievances;
}

