package pt.ipleiria.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.Lob;


@NamedQueries({
        @NamedQuery(
                name = "getAllPublications",
                query = "SELECT DISTINCT pub FROM Publication pub LEFT JOIN FETCH pub.tags ORDER BY pub.filename" // JPQL
        ),
        @NamedQuery(
                name = "getPublications",
                query = "SELECT DISTINCT pub FROM Publication pub LEFT JOIN FETCH pub.tags JOIN pub.authors a WHERE a.username = :username"
        )
})
@Entity
@NamedEntityGraph(
        name = "Publication.withDetails",
        attributeNodes = {
                @NamedAttributeNode("authors"),
                @NamedAttributeNode("tags"),
                @NamedAttributeNode("comments")
        }
)
public class Publication {
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Id
    private long id;
    private String filename;
    private String filepath;
    //This maps the publication por collaborator na tabela de chave primaria com chave composta
    @ManyToMany(mappedBy = "publications")
    private Set<Collaborator> authors;

    // The username of the original uploader - cannot be removed as author
    private String originalUploader;

    private String type;

    @OneToMany(mappedBy = "publication")
    private Set<Comment> comments;

    private long commentCount;

    //Ascrentar a relação do ratings
    @OneToMany(mappedBy="publication")
    private Set<Rating> ratings;

    private double averageRating;
    private long ratingCount;
    //
    private Boolean confidential;

    @Lob
    private String summaryAI;

    private String title;

    private Boolean visible;

    private Boolean disableComments;

    @ManyToMany(mappedBy="publications", fetch = FetchType.LAZY)
    private Set<Tag> tags;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public Publication() {
    }

    public Publication(String filename, String filepath) {
        this.filename = filename;
        this.filepath = filepath;
        this.authors = new HashSet<>();
        this.averageRating = 0.0;
        this.comments = new HashSet<>();
        this.ratings = new HashSet<>();
        this.tags = new HashSet<>();
        this.ratingCount = 0;
        this.commentCount = 0;
        this.disableComments = false;
        this.visible=true;
        this.confidential = false;
        this.summaryAI = "";
        this.title = "";
        this.originalUploader = null;
    }
    public Publication(String filename, String filepath,String title) {
        this.filename = filename;
        this.filepath = filepath;
        this.authors = new HashSet<>();
        this.averageRating = 0.0;
        this.comments = new HashSet<>();
        this.ratings = new HashSet<>();
        this.tags = new HashSet<>();
        this.ratingCount = 0;
        this.commentCount = 0;
        this.disableComments = false;
        this.visible=true;
        this.confidential = false;
        this.summaryAI = "";
        this.title = title;
        this.originalUploader = null;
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

    public String getFilepath() {
        return filepath;
    }

    public void setFilepath(String filepath) {
        this.filepath = filepath;
    }

    public Boolean getVisible() {
        return visible;
    }

    public void setVisible(Boolean visible) {
        this.visible = visible;
    }

    public Set<Collaborator> getAuthors() {
        return authors;
    }

    public void setAuthors(Set<Collaborator> authors) {
        this.authors = authors;
    }

    public Set<Tag> getTags() {
        return tags;
    }

    public void setTags(Set<Tag> tags) {
        this.tags = tags;
    }

    public Set<Comment> getComments() {
        return comments;
    }

    public Set<Rating> getRatings() {
        return ratings;
    }

    public void setRatings(Set<Rating> ratings) {
        this.ratings = ratings;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public long getRatingCount() {
        return ratingCount;
    }

    public void setRatingCount(long ratingCount) {
        this.ratingCount = ratingCount;
    }

    public long getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(long commentCount) {
        this.commentCount = commentCount;
    }

    public Boolean getDisableComments() {
        return disableComments;
    }

    public void setDisableComments(Boolean disableComments) {
        this.disableComments = disableComments;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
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

    public void addAuthor(Collaborator author) {
        this.authors.add(author);
    }

    public void removeAuthor(Collaborator author) {
        this.authors.remove(author);
        author.removePublication(this);
    }

    public String getOriginalUploader() {
        return originalUploader;
    }

    public void setOriginalUploader(String originalUploader) {
        this.originalUploader = originalUploader;
    }

    /**
     * Adds a tag to this publication and synchronizes the owning side.
     * This ensures bidirectional consistency within the same transaction.
     */
    public void addTag(Tag tag) {
        if (tag == null) {
            return;
        }
        this.tags.add(tag);
        // Synchronize the owning side
        if (!tag.getPublications().contains(this)) {
            tag.getPublications().add(this);
        }
    }

    /**
     * Removes a tag from this publication and synchronizes the owning side.
     */
    public void removeTag(Tag tag) {
        if (tag == null) {
            return;
        }
        this.tags.remove(tag);
        tag.getPublications().remove(this);
    }

    //Add comment, increment the commentCount
    public void addComment(Comment comment) {
        comments.add(comment);
        comment.setPublication(this);
        commentCount++;
    }
    //Remove comment, decrement the commentCount
    public void removeComment(Comment comment) {
        comments.remove(comment);
        comment.setPublication(null);
        commentCount--;
    }

    public void addRating(Rating rating) {
        this.ratings.add(rating);
    }

    public Boolean getConfidential() {
        return confidential;
    }

    public void setConfidential(Boolean confidential) {
        this.confidential = confidential;
    }
}
