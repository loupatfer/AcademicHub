package pt.ipleiria.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "ratings", 
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"publication_id", "user_username"})
    },
    indexes = {
        @Index(name = "idx_rating_publication", columnList = "publication_id"),
        @Index(name = "idx_rating_user", columnList = "user_username")
    }
)
@NamedQueries({
    @NamedQuery(
        name = "Rating.findByPublicationAndUser",
        query = "SELECT r FROM Rating r WHERE r.publication.id = :publicationId AND r.user.username = :username"
    ),
    @NamedQuery(
        name = "Rating.getAverageByPublication",
        query = "SELECT AVG(r.value) FROM Rating r WHERE r.publication.id = :publicationId"
    ),
    @NamedQuery(
        name = "Rating.getCountByPublication",
        query = "SELECT COUNT(r) FROM Rating r WHERE r.publication.id = :publicationId"
    )
})
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Min(1)
    @Max(5)
    @Column(nullable = false)
    private int value;

    @ManyToOne(optional = false)
    @JoinColumn(name = "publication_id")
    private Publication publication;

    // optional = true allows orphaned ratings when user is deleted
    @ManyToOne(optional = true)
    @JoinColumn(name = "user_username")
    private Collaborator user;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public Rating() {}

    public Rating(int value, Publication publication, Collaborator user) {
        this.value = value;
        this.publication = publication;
        this.user = user;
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

    public Publication getPublication() {
        return publication;
    }

    public void setPublication(Publication publication) {
        this.publication = publication;
    }

    public Collaborator getUser() {
        return user;
    }

    public void setUser(Collaborator user) {
        this.user = user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
