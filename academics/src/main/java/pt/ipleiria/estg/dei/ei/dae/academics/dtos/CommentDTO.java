package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

import pt.ipleiria.estg.dei.ei.dae.academics.entities.Comment;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class CommentDTO {

    private Long id;
    private String text;
    private String authorUsername;
    //O createdAt por enquanto é string portanto é isso
    private String createdAt;

    private Boolean visible;

    public CommentDTO() {
    }

    public CommentDTO(Long id, String text, String authorUsername, String createdAt, Boolean visible) {
        this.id = id;
        this.text = text;
        this.authorUsername = authorUsername;
        this.createdAt = createdAt;
        this.visible = visible;
    }

    public static CommentDTO from(Comment comment) {
        return new CommentDTO(
                comment.getId(),
                comment.getText(),
                comment.getAuthor() != null ? comment.getAuthor().getUsername() : "[deleted]",
                comment.getCreatedAt().toString(),
                comment.getVisible()
        );
    }

    public static List<CommentDTO> from(Collection<Comment> comments, Boolean isAdminOrResponsible) {
        return comments.stream()
                .filter(comment ->
                        isAdminOrResponsible || Boolean.TRUE.equals(comment.getVisible())
                )
                .map(CommentDTO::from)
                .collect(Collectors.toList());
    }

    // getters & setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getAuthorUsername() {
        return authorUsername;
    }

    public void setAuthorUsername(String authorUsername) {
        this.authorUsername = authorUsername;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getVisible() {
        return visible;
    }

    public void setVisible(Boolean visible) {
        this.visible = visible;
    }
}
