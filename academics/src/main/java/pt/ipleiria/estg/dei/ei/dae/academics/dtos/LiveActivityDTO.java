package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

/**
 * DTO representing a live activity feed item.
 * Used for the real-time activity feed on the statistics dashboard.
 */
public class LiveActivityDTO {
    
    public enum ActivitySource {
        PUBLICATION,  // From PublicationLog
        ADMIN         // From AuditLog
    }
    
    private String id;
    private ActivitySource source;
    private String action;
    private String username;
    private String details;
    private String timestamp;
    
    // Optional context fields
    private Long publicationId;
    private String publicationTitle;
    private String targetUsername;
    
    public LiveActivityDTO() {
    }
    
    public LiveActivityDTO(String id, ActivitySource source, String action, 
                           String username, String details, String timestamp) {
        this.id = id;
        this.source = source;
        this.action = action;
        this.username = username;
        this.details = details;
        this.timestamp = timestamp;
    }
    
    // Factory methods
    
    public static LiveActivityDTO fromPublicationLog(long id, String action, String username, 
                                                      String details, String timestamp,
                                                      Long publicationId, String publicationTitle) {
        LiveActivityDTO dto = new LiveActivityDTO(
            "pub_" + id, ActivitySource.PUBLICATION, action, username, details, timestamp
        );
        dto.publicationId = publicationId;
        dto.publicationTitle = publicationTitle;
        return dto;
    }
    
    public static LiveActivityDTO fromAuditLog(long id, String action, String adminUsername,
                                                String details, String timestamp, String targetUsername) {
        LiveActivityDTO dto = new LiveActivityDTO(
            "audit_" + id, ActivitySource.ADMIN, action, adminUsername, details, timestamp
        );
        dto.targetUsername = targetUsername;
        return dto;
    }
    
    // Getters and setters
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public ActivitySource getSource() {
        return source;
    }
    
    public void setSource(ActivitySource source) {
        this.source = source;
    }
    
    public String getAction() {
        return action;
    }
    
    public void setAction(String action) {
        this.action = action;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getDetails() {
        return details;
    }
    
    public void setDetails(String details) {
        this.details = details;
    }
    
    public String getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
    
    public Long getPublicationId() {
        return publicationId;
    }
    
    public void setPublicationId(Long publicationId) {
        this.publicationId = publicationId;
    }
    
    public String getPublicationTitle() {
        return publicationTitle;
    }
    
    public void setPublicationTitle(String publicationTitle) {
        this.publicationTitle = publicationTitle;
    }
    
    public String getTargetUsername() {
        return targetUsername;
    }
    
    public void setTargetUsername(String targetUsername) {
        this.targetUsername = targetUsername;
    }
}
