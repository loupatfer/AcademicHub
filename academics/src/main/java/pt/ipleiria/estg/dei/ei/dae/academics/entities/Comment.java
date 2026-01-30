package pt.ipleiria.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name="comments", indexes = {
    @Index(name = "idx_comment_publication", columnList = "publication_id"),
    @Index(name = "idx_comment_author", columnList = "author_username"),
    @Index(name = "idx_comment_created", columnList = "createdAt")
})
public class Comment {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;

    @NotBlank
    @Column(length = 1000)
    private String text;

    //Isto faz a relação do comment ao publication
    @ManyToOne(optional = false)
    @JoinColumn(name = "publication_id")
    private Publication publication;

    //Isto faz a relação do comment ao collaborator
    // optional = true allows orphaned comments when user is deleted
    @ManyToOne(optional = true)
    @JoinColumn(name = "author_username")
    private Collaborator author;

    //TODO: colocar isto em outra entidade
    @CreationTimestamp
    private LocalDateTime createdAt;

    private Boolean visible;

    public Comment() {}

    public Comment(String text, Publication publication, Collaborator author) {
        this.text = text;
        this.publication = publication;
        this.author = author;
        this.visible=true;
    }

    public Long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public Publication getPublication() {
        return publication;
    }

    public Collaborator getAuthor() {
        return author;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setPublication(Publication publication) {
        this.publication = publication;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setAuthor(Collaborator author) {
        this.author = author;
    }

    public Boolean getVisible() {
        return visible;
    }

    public void setVisible(Boolean visible) {
        this.visible = visible;
    }
}
