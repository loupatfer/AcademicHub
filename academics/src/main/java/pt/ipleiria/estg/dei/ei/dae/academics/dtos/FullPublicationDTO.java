package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

import pt.ipleiria.estg.dei.ei.dae.academics.entities.Publication;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class FullPublicationDTO {

    private long id;
    private String filename;
    private List<TagDTO> tags;
    private Long ratingCount;
    private Double averageRating;
    private Long commentCount;
    private boolean disable;
    private boolean visible;
    private boolean confidential;
    private List<AuthorDTO> authors;
    private String createdAt;
    private String summaryAI;
    private String title;
    private String originalUploader;


    public FullPublicationDTO() {
    }


    public List<TagDTO> getTags() {
        return tags;
    }

    public void setTags(List<TagDTO> tags) {
        this.tags = tags;
    }

    public FullPublicationDTO(long id,
                          String filename,
                          String title,
                          List<TagDTO> tags,
                          long ratingCount,
                          double averageRating,
                          long commentCount,
                          boolean disable,
                          boolean visible,
                          boolean confidential,
                          List<AuthorDTO> authors,
                          String createdAt,
                          String summaryAI,
                          String originalUploader) {
        this.id = id;
        this.filename = filename;
        this.title=title;
        this.tags = tags;
        this.ratingCount = ratingCount;
        this.averageRating = averageRating;
        this.commentCount = commentCount;
        this.disable = disable;
        this.visible = visible;
        this.confidential = confidential;
        this.authors = authors;
        this.createdAt = createdAt;
        this.summaryAI = summaryAI;
        this.originalUploader = originalUploader;

    }


    //O getTags é interessante
    public static FullPublicationDTO from(Publication publication,Boolean isCollaborator) {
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

        return new FullPublicationDTO(
                publication.getId(),
                publication.getFilename(),
                publication.getTitle(),
                publication.getTags().stream().map(TagDTO::from).collect(Collectors.toList()),
                publication.getRatingCount(),
                publication.getAverageRating(),
                count,
                publication.getDisableComments(),
                publication.getVisible(),
                Boolean.TRUE.equals(publication.getConfidential()),
                AuthorDTO.from(publication.getAuthors()),
                publication.getCreatedAt().toString(),
                publication.getSummaryAI(),
                publication.getOriginalUploader()
        );
    }

    public static List<FullPublicationDTO> from(
            Collection<Publication> publications,
            boolean isCollaborator
    ) {
        return publications.stream()
                .map(p -> FullPublicationDTO.from(p, isCollaborator))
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

    public List<AuthorDTO> getAuthors() {
        return authors;
    }

    public void setAuthors(List<AuthorDTO> authors) {
        this.authors = authors;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getSummaryAI() {
        return summaryAI;
    }

    public void setSummaryAI(String summaryAI) {
        this.summaryAI = summaryAI;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getOriginalUploader() {
        return originalUploader;
    }

    public void setOriginalUploader(String originalUploader) {
        this.originalUploader = originalUploader;
    }
}
