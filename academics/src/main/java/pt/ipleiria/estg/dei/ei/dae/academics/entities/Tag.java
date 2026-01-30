package pt.ipleiria.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"name"})
        }
)
@NamedQueries({
        @NamedQuery(
                name = "getAllTags",
                query = "SELECT t FROM Tag t ORDER BY t.name" // JPQL
        )
})
public class Tag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;


    private String name;

    @Enumerated(EnumType.STRING)
    private ScientificArea scientificArea = ScientificArea.OUTRO;

    //Isto cria uma tabela que utiliza a chaves primarias do tags e do publications
    @ManyToMany
    @JoinTable(
            name = "publication_tags",
            joinColumns = @JoinColumn(
                    name = "tag_id",
                    referencedColumnName = "id"
            ),
            inverseJoinColumns = @JoinColumn(
                    name = "publication_id",
                    referencedColumnName = "id"
            )
    )
    private Set<Publication> publications = new HashSet<Publication>();


    /*
     *This enables the inverse side of the subscriptions relationship
     */
    @ManyToMany(mappedBy = "subscriptions")
    private Set<Collaborator> subscribers = new HashSet<>();


    public Tag() {}

    public Tag(String name) {
        this.name = name;
        this.scientificArea = ScientificArea.OUTRO;
    }

    public Tag(String name, ScientificArea scientificArea) {
        this.name = name;
        this.scientificArea = scientificArea != null ? scientificArea : ScientificArea.OUTRO;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ScientificArea getScientificArea() {
        return scientificArea;
    }

    public void setScientificArea(ScientificArea scientificArea) {
        this.scientificArea = scientificArea != null ? scientificArea : ScientificArea.OUTRO;
    }

    public Set<Publication> getPublications() {
        return publications;
    }

    public void setPublications(Set<Publication> publications) {
        this.publications = publications;
    }

    /**
     * Adds a publication to this tag and synchronizes the inverse side.
     * This ensures bidirectional consistency within the same transaction.
     * @param publication The publication to add.
     */
    public void addPublication(Publication publication) {
        if (publication == null) {
            return;
        }
        this.publications.add(publication);
        // Synchronize the inverse side
        if (!publication.getTags().contains(this)) {
            publication.getTags().add(this);
        }
    }

    /**
     * Removes a publication from this tag and synchronizes the inverse side.
     * @param publication The publication to remove.
     */
    public void removePublication(Publication publication) {
        if (publication == null) {
            return;
        }
        this.publications.remove(publication);
        publication.getTags().remove(this);
    }

    /**
     * @return the id of the tag
     */
    public long getId() {
        return id;
    }

    /**
     * Returns the set of collaborators subscribed to this tag.
     * @return A set of subscribed collaborators.
     */
    public Set<Collaborator> getSubscribers() {
        return subscribers;
    }
}
