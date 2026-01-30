package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Collaborator;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Publication;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.ScientificArea;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Tag;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;

import java.util.HashSet;
import java.util.List;

@Stateless
public class TagBean {
    @PersistenceContext
    private EntityManager entityManager;
    
    @EJB
    private AuditLogBean auditLogBean;
    
    @EJB
    private TagNotificationBean tagNotificationBean;

    public Tag create(String name, String adminUsername) {
        return create(name, null, adminUsername);
    }

    public Tag create(String name, ScientificArea scientificArea, String adminUsername) {
        Tag tag = new Tag(name, scientificArea);
        entityManager.persist(tag);
        entityManager.flush();
        auditLogBean.logAction(adminUsername, "TAG_CREATED", tag.getName(), 
                "Tag created with ID: " + tag.getId() + ", Area: " + tag.getScientificArea().getDisplayName());
        return tag;
    }
    public List<Tag> findAll() {
        // Maps to named query: "SELECT t FROM Tag t ORDER BY t.name"
        return entityManager.createNamedQuery("getAllTags", Tag.class).getResultList();
    }
    //encontra tag com o seu id
    public Tag find(long code) throws MyEntityNotFoundException {
        var tag = entityManager.find(Tag.class, code);
        if (tag == null) {
            throw new MyEntityNotFoundException("Tag " + code + " not found");
        }
        return tag;
    }

    public List<Tag> search(String q) {
        return entityManager.createQuery(
                        "SELECT t FROM Tag t WHERE LOWER(t.name) LIKE LOWER(:q)",
                        Tag.class)
                .setParameter("q", "%" + q + "%")
                .getResultList();
    }

    /**
     * Finds a tag with its subscribers eagerly loaded.
     * @param tagId The ID of the tag
     * @return Tag with subscribers initialized
     * @throws MyEntityNotFoundException if tag not found
     */
    public Tag findWithSubscribers(long tagId) throws MyEntityNotFoundException {
        try {
            return entityManager.createQuery(
                    "SELECT t FROM Tag t LEFT JOIN FETCH t.subscribers WHERE t.id = :tagId",
                    Tag.class)
                    .setParameter("tagId", tagId)
                    .getSingleResult();
        } catch (jakarta.persistence.NoResultException e) {
            throw new MyEntityNotFoundException("Tag " + tagId + " not found");
        }
    }

    /**
     * Deletes a tag by its ID.
     * @param id The ID of the tag to delete.
     */
    public void delete(long id, String adminUsername) throws MyEntityNotFoundException {
        // Load tag with subscribers for notification
        Tag tag = findWithSubscribers(id);
        String tagName = tag.getName();

        // Notify subscribers before deletion (excluding the admin who deleted it)
        tagNotificationBean.notifyTagDeleted(tag, adminUsername);

        // Step 1: Remove tag from all subscribers (owning side of tag_subscriptions)
        // Use defensive copy to avoid ConcurrentModificationException
        for (Collaborator subscriber : new HashSet<>(tag.getSubscribers())) {
            subscriber.removeSubscription(tag);
        }

        // Step 2: Synchronize the inverse side (Publications)
        // This ensures no Publication object in memory still points to this deleted tag
        for (Publication publication : new HashSet<>(tag.getPublications())) {
            publication.getTags().remove(tag);
        }

        // Step 3: Remove the tag
        entityManager.remove(tag);
        
        auditLogBean.logAction(adminUsername, "TAG_DELETED", tagName, 
                "Tag deleted with ID: " + id);
    }
}
