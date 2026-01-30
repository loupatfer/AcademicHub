package pt.ipleiria.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_audit_admin", columnList = "adminUsername"),
    @Index(name = "idx_audit_target", columnList = "targetUsername"),
    @Index(name = "idx_audit_action", columnList = "action"),
    @Index(name = "idx_audit_timestamp", columnList = "timestamp")
})
@NamedQueries({
    @NamedQuery(name = "AuditLog.findAll", query = "SELECT a FROM AuditLog a ORDER BY a.timestamp DESC"),
    @NamedQuery(name = "AuditLog.findByAdmin", query = "SELECT a FROM AuditLog a WHERE a.adminUsername = :adminUsername ORDER BY a.timestamp DESC"),
    @NamedQuery(name = "AuditLog.findByTarget", query = "SELECT a FROM AuditLog a WHERE a.targetUsername = :targetUsername ORDER BY a.timestamp DESC"),
    @NamedQuery(name = "AuditLog.findByAction", query = "SELECT a FROM AuditLog a WHERE a.action = :action ORDER BY a.timestamp DESC")
})
public class AuditLog extends Versionable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @CreationTimestamp
    private LocalDateTime timestamp;
    @NotBlank
    private String adminUsername;
    @NotBlank
    private String action;
    @NotBlank
    private String targetUsername;
    @NotBlank
    private String details;

    private String ipAddress;

    public AuditLog() {
    }

    public AuditLog(long id, LocalDateTime timestamp, String adminUsername, String action, String targetUsername, String details, String ipAddress) {
        this.id = id;
        this.timestamp = timestamp;
        this.adminUsername = adminUsername;
        this.action = action;
        this.targetUsername = targetUsername;
        this.details = details;
        this.ipAddress = ipAddress;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getTargetUsername() {
        return targetUsername;
    }

    public void setTargetUsername(String targetUsername) {
        this.targetUsername = targetUsername;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getAdminUsername() {
        return adminUsername;
    }

    public void setAdminUsername(String adminUsername) {
        this.adminUsername = adminUsername;
    }
}
