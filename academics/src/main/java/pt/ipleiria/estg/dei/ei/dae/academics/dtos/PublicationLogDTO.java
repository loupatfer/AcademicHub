package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.CreationTimestamp;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.AuditLog;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.PublicationLog;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class PublicationLogDTO {
    private Long id;
    private String timestamp;
    private String username;
    private String action;
    private Long targetPublicationId;
    private String details;

    public PublicationLogDTO(Long id, String timestamp, String username, String action, Long targetPublicationId, String details) {
        this.id = id;
        this.timestamp = timestamp;
        this.username = username;
        this.action = action;
        this.targetPublicationId = targetPublicationId;
        this.details = details;
    }
    public static PublicationLogDTO from(PublicationLog log) {
        return new PublicationLogDTO(
                log.getId(),
                log.getTimestamp() != null ? log.getTimestamp().toString() : null,
                log.getUsername(),
                log.getAction(),
                log.getTargetPublicationId(),
                log.getDetails()
        );
    }

    public static List<PublicationLogDTO> from(List<PublicationLog> logs) {
        return logs.stream().map(PublicationLogDTO::from).collect(Collectors.toList());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Long getTargetPublicationId() {
        return targetPublicationId;
    }

    public void setTargetPublicationId(Long targetPublicationId) {
        this.targetPublicationId = targetPublicationId;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
