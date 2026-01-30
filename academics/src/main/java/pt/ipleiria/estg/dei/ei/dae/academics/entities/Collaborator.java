package pt.ipleiria.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.*;
import java.util.Set;
import java.util.HashSet;

@Entity
@NamedQueries({
        @NamedQuery(
                name = "getAllCollaborators",
                query = "SELECT c FROM Collaborator c ORDER BY c.name" // JPQL
        ),
        @NamedQuery(
                name = "getCollaborator",
                query = "SELECT c FROM Collaborator c WHERE c.username = :username"
        )
})
/*@Table(name = "collaborator",
        uniqueConstraints = { @UniqueConstraint(columnNames = "email") })*/
public class Collaborator extends User {

    //Isto cria a tabela de relação do colaborador e das publicações,
    // é colaborador pois o user não guarda em si publications é a partir do colaborador
    @ManyToMany
    @JoinTable(
            name = "collaborator_publication",
            joinColumns = @JoinColumn(
                    name = "collaborator_username",
                    referencedColumnName = "username"
            ),
            inverseJoinColumns = @JoinColumn(
                    name = "publication_id",
                    referencedColumnName = "id"
            )
    )
    private Set<Publication> publications = new HashSet<>();;

    @OneToMany(mappedBy = "author")
    private Set<Comment> comments = new HashSet<>();

    /*
     *This creates the relationship table between collaborators and tags for subscriptions
     */
    @ManyToMany
    @JoinTable(
            name = "tag_subscriptions",
            joinColumns = @JoinColumn(name = "collaborator_username", referencedColumnName = "username"),
            inverseJoinColumns = @JoinColumn(name = "tag_id", referencedColumnName = "id")
    )
    private Set<Tag> subscriptions = new HashSet<>();




    // Default constructor (required by JPA)
    public Collaborator() {
    }

    // Constructor with all attributes
    public Collaborator(String username, String password, String name, String email) {
        super(username, password, name, email);
    }


    // Getters and Setters

    public Set<Publication> getPublications() {
        return publications;
    }

    public void setPublications(Set<Publication> publications) {
        this.publications = publications;
    }

    //Isto é para adicionar ou remover um publicação da lista do user
    public void addPublication(Publication publication) {
        this.publications.add(publication);
    }
    public void removePublication(Publication publication) {
        this.publications.remove(publication);
    }

    /**
    * This method returns the set of tags the collaborator is subscribed to.
    */
    public Set<Tag> getSubscriptions() {
        return subscriptions;
    }

    /**
    * This method adds a tag to the collaborator's subscriptions and synchronizes the inverse side.
    * This ensures bidirectional consistency within the same transaction.
    * @param tag The tag to subscribe to.
    */
    public void addSubscription(Tag tag) {
        if (tag == null) {
            return;
        }
        this.subscriptions.add(tag);
        // Synchronize the inverse side
        if (!tag.getSubscribers().contains(this)) {
            tag.getSubscribers().add(this);
        }
    }

    /**
     * This method removes a tag from the collaborator's subscriptions and synchronizes the inverse side.
     * @param tag The tag to unsubscribe from.
     */
    public void removeSubscription(Tag tag) {
        if (tag == null) {
            return;
        }
        this.subscriptions.remove(tag);
        tag.getSubscribers().remove(this);
    }

}
