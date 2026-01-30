package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

import pt.ipleiria.estg.dei.ei.dae.academics.entities.Comment;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Publication;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.PublicationLog;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Rating;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO representing a user activity item in the activity history.
 * Supports multiple activity types: UPLOAD, COMMENT, RATING, ACTION
 */
public class UserActivityDTO implements Comparable<UserActivityDTO> {

    public enum ActivityType {
        UPLOAD,
        COMMENT,
        RATING,
        ACTION
    }

    private ActivityType type;
    private String timestamp;
    private LocalDateTime timestampRaw; // For sorting purposes, not serialized
    private String description;

    // Publication-related fields (used by all types)
    private Long publicationId;
    private String publicationTitle;

    // Comment-specific fields
    private Long commentId;
    private String commentText;

    // Rating-specific fields
    private Integer ratingValue;

    // Action-specific fields (from PublicationLog)
    private String action;
    private String actionDetails;

    public UserActivityDTO() {
    }

    // Private constructor for builder-like pattern
    private UserActivityDTO(ActivityType type, LocalDateTime timestamp, String description) {
        this.type = type;
        this.timestampRaw = timestamp;
        this.timestamp = timestamp != null ? timestamp.toString() : null;
        this.description = description;
    }

    /**
     * Creates a UserActivityDTO from a Publication (upload activity)
     */
    public static UserActivityDTO fromUpload(Publication publication) {
        UserActivityDTO dto = new UserActivityDTO(
                ActivityType.UPLOAD,
                publication.getCreatedAt(),
                "You uploaded a publication"
        );
        dto.publicationId = publication.getId();
        dto.publicationTitle = publication.getTitle() != null && !publication.getTitle().isEmpty()
                ? publication.getTitle()
                : publication.getFilename();
        return dto;
    }

    /**
     * Creates a UserActivityDTO from a Comment
     */
    public static UserActivityDTO fromComment(Comment comment) {
        UserActivityDTO dto = new UserActivityDTO(
                ActivityType.COMMENT,
                comment.getCreatedAt(),
                "You commented on a publication"
        );
        dto.commentId = comment.getId();
        dto.commentText = comment.getText();
        if (comment.getPublication() != null) {
            dto.publicationId = comment.getPublication().getId();
            dto.publicationTitle = comment.getPublication().getTitle() != null
                    && !comment.getPublication().getTitle().isEmpty()
                    ? comment.getPublication().getTitle()
                    : comment.getPublication().getFilename();
        }
        return dto;
    }

    /**
     * Creates a UserActivityDTO from a Rating
     */
    public static UserActivityDTO fromRating(Rating rating) {
        UserActivityDTO dto = new UserActivityDTO(
                ActivityType.RATING,
                rating.getCreatedAt(),
                "You rated a publication"
        );
        dto.ratingValue = rating.getValue();
        if (rating.getPublication() != null) {
            dto.publicationId = rating.getPublication().getId();
            dto.publicationTitle = rating.getPublication().getTitle() != null
                    && !rating.getPublication().getTitle().isEmpty()
                    ? rating.getPublication().getTitle()
                    : rating.getPublication().getFilename();
        }
        return dto;
    }

    /**
     * Creates a UserActivityDTO from a PublicationLog (action)
     */
    public static UserActivityDTO fromPublicationLog(PublicationLog log, String publicationTitle) {
        UserActivityDTO dto = new UserActivityDTO(
                ActivityType.ACTION,
                log.getTimestamp(),
                getActionDescription(log.getAction())
        );
        dto.action = log.getAction();
        dto.actionDetails = log.getDetails();
        dto.publicationId = log.getTargetPublicationId();
        dto.publicationTitle = publicationTitle;
        return dto;
    }

    /**
     * Converts action code to human-readable description
     */
    private static String getActionDescription(String action) {
        if (action == null) return "You performed an action";
        return switch (action.toUpperCase()) {
            case "UPLOAD" -> "You uploaded a publication";
            case "UPDATE" -> "You updated a publication";
            case "DELETE" -> "You deleted a publication";
            case "ADD_COMMENT" -> "You added a comment";
            case "DELETE_COMMENT" -> "You deleted a comment";
            case "ADD_RATING" -> "You rated a publication";
            case "UPDATE_RATING" -> "You updated your rating";
            case "UPDATE_VISIBILITY" -> "You changed publication visibility";
            case "ADD_TAG" -> "You added a tag to a publication";
            case "REMOVE_TAG" -> "You removed a tag from a publication";
            case "ADD_AUTHOR" -> "You added an author to a publication";
            case "REMOVE_AUTHOR" -> "You removed an author from a publication";
            default -> "You performed an action: " + action;
        };
    }

    /**
     * Bulk conversion methods
     */
    public static List<UserActivityDTO> fromUploads(Collection<Publication> publications) {
        return publications.stream()
                .map(UserActivityDTO::fromUpload)
                .collect(Collectors.toList());
    }

    public static List<UserActivityDTO> fromComments(Collection<Comment> comments) {
        return comments.stream()
                .map(UserActivityDTO::fromComment)
                .collect(Collectors.toList());
    }

    public static List<UserActivityDTO> fromRatings(Collection<Rating> ratings) {
        return ratings.stream()
                .map(UserActivityDTO::fromRating)
                .collect(Collectors.toList());
    }

    /**
     * Sort by timestamp descending (most recent first)
     */
    @Override
    public int compareTo(UserActivityDTO other) {
        if (this.timestampRaw == null && other.timestampRaw == null) return 0;
        if (this.timestampRaw == null) return 1;
        if (other.timestampRaw == null) return -1;
        return other.timestampRaw.compareTo(this.timestampRaw); // Descending order
    }

    // Getters and Setters

    public ActivityType getType() {
        return type;
    }

    public void setType(ActivityType type) {
        this.type = type;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public Long getCommentId() {
        return commentId;
    }

    public void setCommentId(Long commentId) {
        this.commentId = commentId;
    }

    public String getCommentText() {
        return commentText;
    }

    public void setCommentText(String commentText) {
        this.commentText = commentText;
    }

    public Integer getRatingValue() {
        return ratingValue;
    }

    public void setRatingValue(Integer ratingValue) {
        this.ratingValue = ratingValue;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getActionDetails() {
        return actionDetails;
    }

    public void setActionDetails(String actionDetails) {
        this.actionDetails = actionDetails;
    }
}
