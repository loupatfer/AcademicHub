package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

import pt.ipleiria.estg.dei.ei.dae.academics.entities.AuditLog;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO for AuditLog entity.
 */
public class AuditLogDTO {

    private Long id;
    private String timestamp;
    private String adminUsername;
    private String action;
    private String targetUsername;
    private String details;
    private String ipAddress;

    public AuditLogDTO() {}

    public AuditLogDTO(Long id, String timestamp, String adminUsername, 
                       String action, String targetUsername, String details, String ipAddress) {
        this.id = id;
        this.timestamp = timestamp;
        this.adminUsername = adminUsername;
        this.action = action;
        this.targetUsername = targetUsername;
        this.details = details;
        this.ipAddress = ipAddress;
    }

    public static AuditLogDTO from(AuditLog log) {
        return new AuditLogDTO(
            log.getId(),
            log.getTimestamp() != null ? log.getTimestamp().toString() : null,
            log.getAdminUsername(),
            log.getAction(),
            log.getTargetUsername(),
            log.getDetails(),
            log.getIpAddress()
        );
    }

    public static List<AuditLogDTO> from(List<AuditLog> logs) {
        return logs.stream().map(AuditLogDTO::from).collect(Collectors.toList());
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getAdminUsername() { return adminUsername; }
    public void setAdminUsername(String adminUsername) { this.adminUsername = adminUsername; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getTargetUsername() { return targetUsername; }
    public void setTargetUsername(String targetUsername) { this.targetUsername = targetUsername; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
}

