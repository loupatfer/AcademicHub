package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

import pt.ipleiria.estg.dei.ei.dae.academics.entities.Publication;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class SimplePublicationDTO {
    private long id;
    private String filename;
    private Long ratingCount;
    private Double averageRating;
    private Long commentCount;
    private boolean disable;
    private boolean visible;

    public SimplePublicationDTO() {
    }



    public SimplePublicationDTO(long id,
                          String filename,
                          long ratingCount,
                          double averageRating,
                          long commentCount,
                          boolean disable,
                          boolean visible) {
        this.id = id;
        this.filename = filename;
        this.ratingCount = ratingCount;
        this.averageRating = averageRating;
        this.commentCount = commentCount;
        this.disable = disable;
        this.visible = visible;

    }


    //O getTags é interessante
    public static SimplePublicationDTO from(Publication publication, Boolean isCollaborator) {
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

        return new SimplePublicationDTO(
                publication.getId(),
                publication.getFilename(),
                publication.getRatingCount(),
                publication.getAverageRating(),
                count,
                publication.getDisableComments(),
                publication.getVisible()
        );
    }

    public static List<SimplePublicationDTO> from(
            Collection<Publication> publications,
            boolean isCollaborator
    ) {
        return publications.stream()
                .map(p -> SimplePublicationDTO.from(p, isCollaborator))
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
}
