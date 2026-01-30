package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

import pt.ipleiria.estg.dei.ei.dae.academics.entities.Publication;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.ScientificArea;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Tag;

import java.util.*;
import java.util.Comparator;
import java.util.stream.Collectors;

public class PublicationDTO {
    private long id;
    private String filename;
    private List<TagDTO> tags;
    private List<AuthorDTO> authors;
    private Long ratingCount;
    private Double averageRating;
    private Long commentCount;
    private boolean disable;
    private boolean visible;
    private boolean confidential;
    private String title;
    private String createdAt;
    private String scientificArea;

    public PublicationDTO() {
    }

    public List<TagDTO> getTags() {
        return tags;
    }

    public void setTags(List<TagDTO> tags) {
        this.tags = tags;
    }

    public PublicationDTO(long id,
                          String filename,
                          String title,
                          List<TagDTO> tags,
                          List<AuthorDTO> authors,
                          long ratingCount,
                          double averageRating,
                          long commentCount,
                          boolean disable,
                          boolean visible,
                          boolean confidential,
                          String createdAt,
                          String scientificArea
                          ) {
        this.id = id;
        this.filename = filename;
        this.title = title;
        this.tags = tags;
        this.authors = authors;
        this.ratingCount = ratingCount;
        this.averageRating = averageRating;
        this.commentCount = commentCount;
        this.disable = disable;
        this.visible = visible;
        this.confidential = confidential;
        this.createdAt = createdAt;
        this.scientificArea = scientificArea;


    }


    //O getTags é interessante
    public static PublicationDTO from(Publication publication,Boolean isCollaborator) {
        long count;
        if (!isCollaborator) {
            count = publication.getCommentCount();
        } else {
            count = publication.getComments().stream()
                    .filter(comment ->
                            Boolean.TRUE.equals(comment.getVisible())
                    )
                    .count();
        }

        // Compute scientific area from tags (most common area)
        String scientificArea = computeScientificArea(publication.getTags());

        return new PublicationDTO(
                publication.getId(),
                publication.getFilename(),
                publication.getTitle(),
                publication.getTags().stream().map(TagDTO::from).collect(Collectors.toList()),
                AuthorDTO.from(publication.getAuthors()),
                publication.getRatingCount(),
                publication.getAverageRating(),
                count,
                publication.getDisableComments(),
                publication.getVisible(),
                Boolean.TRUE.equals(publication.getConfidential()),
                publication.getCreatedAt() != null ? publication.getCreatedAt().toString() : null,
                scientificArea
        );
    }

    /**
     * Computes the primary scientific area based on tags.
     * Returns the most common scientific area among tags, or "Outro" if none.
     * Uses enum ordinal for deterministic tie-breaking.
     */
    private static String computeScientificArea(Set<Tag> tags) {
        if (tags == null || tags.isEmpty()) {
            return ScientificArea.OUTRO.getDisplayName();
        }

        Map<ScientificArea, Long> areaCounts = tags.stream()
                .filter(tag -> tag.getScientificArea() != null)
                .collect(Collectors.groupingBy(Tag::getScientificArea, Collectors.counting()));

        // Find the most common area (excluding OUTRO if there are other areas)
        // Use enum ordinal for deterministic tie-breaking
        return areaCounts.entrySet().stream()
                .filter(e -> e.getKey() != ScientificArea.OUTRO || areaCounts.size() == 1)
                .max(Comparator.comparingLong(Map.Entry<ScientificArea, Long>::getValue)
                        .thenComparingInt(e -> -e.getKey().ordinal()))
                .map(e -> e.getKey().getDisplayName())
                .orElse(ScientificArea.OUTRO.getDisplayName());
    }

    public static List<PublicationDTO> from(
            Collection<Publication> publications,
            boolean isCollaborator
    ) {
        return publications.stream()
                .map(p -> PublicationDTO.from(p, isCollaborator))
                .collect(Collectors.toList());
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public Long getRatingCount() {
        return ratingCount;
    }

    public void setRatingCount(Long ratingCount) {
        this.ratingCount = ratingCount;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public Long getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Long commentCount) {
        this.commentCount = commentCount;
    }

    public boolean isDisable() {
        return disable;
    }

    public void setDisable(boolean disable) {
        this.disable = disable;
    }
    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isConfidential() {
        return confidential;
    }

    public void setConfidential(boolean confidential) {
        this.confidential = confidential;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public List<AuthorDTO> getAuthors() {
        return authors;
    }

    public void setAuthors(List<AuthorDTO> authors) {
        this.authors = authors;
    }

    public String getScientificArea() {
        return scientificArea;
    }

    public void setScientificArea(String scientificArea) {
        this.scientificArea = scientificArea;
    }
}

