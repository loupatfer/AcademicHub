package pt.ipleiria.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "publication_logs", indexes = {
        @Index(name = "idx_log_username", columnList = "username"),
        @Index(name = "idx_log_publication_id", columnList = "targetPublicationId"),
        @Index(name = "idx_log_action", columnList = "action"),
        @Index(name = "idx_log_timestamp", columnList = "timestamp")
})
@NamedQueries({
        @NamedQuery(name = "PublicationLog.findAll", query = "SELECT p FROM PublicationLog p ORDER BY p.timestamp DESC"),
        @NamedQuery(name = "PublicationLog.findByUser", query = "SELECT p FROM PublicationLog p WHERE p.username = :username ORDER BY p.timestamp DESC"),
        @NamedQuery(name = "PublicationLog.findByPublication", query = "SELECT p FROM PublicationLog p WHERE p.targetPublicationId = :targetPublicationId ORDER BY p.timestamp DESC"),
        @NamedQuery(name = "PublicationLog.findByAction", query = "SELECT p FROM PublicationLog p WHERE p.action = :action ORDER BY p.timestamp DESC")
})
public class PublicationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @CreationTimestamp
    private LocalDateTime timestamp;
    @NotBlank
    private String username;
    @NotBlank
    private String action;


    private long targetPublicationId;
    @NotBlank
    private String details;

    private String ipAddress;



    public PublicationLog(LocalDateTime timestamp, String username, String action, long targetPublicationId, String details, String ipAddress) {
        this.timestamp = timestamp;
        this.username = username;
        this.action = action;
        this.targetPublicationId = targetPublicationId;
        this.details = details;
        this.ipAddress = ipAddress;
    }

    public PublicationLog() {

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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public long getTargetPublicationId() {
        return targetPublicationId;
    }

    public void setTargetPublicationId(long targetPublicationId) {
        this.targetPublicationId = targetPublicationId;
    }


}
