package ADproject.Grievance.Routing.Entity;

public enum GrievanceStatus {
    REGISTERED("Registered"),
    ASSIGNED("Assigned to Department"),
    IN_PROGRESS("Under Review"),
    RESOLVED("Resolved"),
    CLOSED("Closed"),
    REJECTED("Rejected"),
    ESCALATED("Escalated");

    private final String displayName;

    GrievanceStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

