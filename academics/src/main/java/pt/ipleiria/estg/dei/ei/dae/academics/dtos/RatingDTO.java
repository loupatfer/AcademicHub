package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

import pt.ipleiria.estg.dei.ei.dae.academics.entities.Rating;

public class RatingDTO {

    private Long id;
    private int value;
    private String username;
    private Long publicationId;
    private String createdAt;

    public RatingDTO() {}

    public RatingDTO(Long id, int value, String username, Long publicationId, String createdAt) {
        this.id = id;
        this.value = value;
        this.username = username;
        this.publicationId = publicationId;
        this.createdAt = createdAt;
    }

    public static RatingDTO from(Rating rating) {
        return new RatingDTO(
            rating.getId(),
            rating.getValue(),
            rating.getUser() != null ? rating.getUser().getUsername() : "[deleted]",
            rating.getPublication().getId(),
            rating.getCreatedAt() != null ? rating.getCreatedAt().toString() : null
        );
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getPublicationId() {
        return publicationId;
    }

    public void setPublicationId(Long publicationId) {
        this.publicationId = publicationId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
