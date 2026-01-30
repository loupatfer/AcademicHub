package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;
import org.hibernate.Hibernate;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Collaborator;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyConstraintViolationException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.academics.security.Hasher;

import java.util.List;




@Stateless
public class CollaboratorBean {
    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private TagBean tagBean;
    @EJB
    private PublicationBean publicationBean;

    public Collaborator create(String username, String password, String name, String email) throws MyEntityExistsException, MyEntityNotFoundException, MyConstraintViolationException {
        if (exists(username)) {
            throw new MyEntityExistsException("User with username " + username + " already exists");
        }

        //Course course = courseBean.find(course_id);
        Collaborator collaborator = null;


        /*var studentToFind = entityManager.find(Student.class, username);
        if (studentToFind != null) {
            throw new MyEntityExistsException("Student with username " + username + " already exists");
        }*/

        try {
            collaborator = new Collaborator(username, Hasher.hash(password),
                    name, email);
            entityManager.persist(collaborator);
            //course.addStudent(collaborator);
            //entityManager.flush();
        } catch (ConstraintViolationException e) {
            throw new MyConstraintViolationException(e);
        }

            return collaborator;
        }
    public List<Collaborator> findAll() {
        // remember, maps to: “SELECT s FROM Student s ORDER BY s.name”
        return entityManager.createNamedQuery("getAllCollaborators", Collaborator.class).getResultList();
    }
    public Collaborator find(String username) {
        return entityManager
                .createNamedQuery("getCollaborator", Collaborator.class)
                .setParameter("username", username)
                .getSingleResult();

    }
    public void addPublicationToUser(String username, long pub_id) throws MyEntityNotFoundException {
        var collaborator = entityManager.find(Collaborator.class, username);
        if (collaborator == null) {
            throw new RuntimeException("user " + username + " not found");
        }
        var publication = publicationBean.find(pub_id);

        collaborator.addPublication(publication);
        //collaborator.setCourse(publication.getCourse());
        publication.addAuthor(collaborator);
        //publication.setCourse(collaborator.getCourse());
    }
    public Collaborator findWithPublications(String username){
        var collaborator = this.find(username);
        Hibernate.initialize(collaborator.getSubscriptions());
        Hibernate.initialize(collaborator.getPublications());
        collaborator.getPublications().forEach(p -> {
            Hibernate.initialize(p.getTags());
            Hibernate.initialize(p.getAuthors());
            Hibernate.initialize(p.getComments());
            Hibernate.initialize(p.getRatings());
        });
        return collaborator;
    }
    public void update(String username, String name, String email
                       ) {
        Collaborator collaborator = entityManager.find(Collaborator.class, username);
        if (collaborator == null) {
            System.err.println("ERROR_USER_NOT_FOUND: " + username);
            return;
        }
        entityManager.lock(collaborator, LockModeType.OPTIMISTIC);
        collaborator.setName(name);
        collaborator.setEmail(email);

    }
    private boolean exists(String username) {
        var studentToFind = entityManager.find(Collaborator.class, username);
        if (studentToFind != null) {
            return true;
        }
        return false;
    }


    /**
     * This method allows a collaborator to subscribe to a tag.
     * @param username The username of the collaborator.
     * @param tagId The ID of the tag to subscribe to.
     * @throws MyEntityNotFoundException if either the collaborator or the tag does not
     */
    @Transactional
    public void subscribeToTag(String username, long tagId) throws MyEntityNotFoundException, MyEntityExistsException {
        Collaborator collaborator = find(username);
        var tag = tagBean.find(tagId);

        if(collaborator.getSubscriptions().contains(tag)) {
            throw new MyEntityExistsException("Collaborator " + username + " is already subscribed to tag " + tagId);
        }

        collaborator.addSubscription(tag);
    }


    /**
     * This method allows a collaborator to unsubscribe from a tag.
     * @param username The username of the collaborator.
     * @param tagId The ID of the tag to unsubscribe from.
     * @throws MyEntityNotFoundException if either the collaborator or the tag does not exist.
     */
    @Transactional
    public void unsubscribeFromTag(String username, long tagId) throws MyEntityNotFoundException {
        Collaborator collaborator = find(username);
        var tag = tagBean.find(tagId);

        if(!collaborator.getSubscriptions().contains(tag)) {
            throw new MyEntityNotFoundException("Collaborator " + username + " is not subscribed to tag " + tagId);
        }

        collaborator.removeSubscription(tag);
    }


    /**
     * The findWithSubscriptions method is a specialized "fetcher" designed to overcome the Lazy Loading barrier in Jakarta EE and JPA
     * It retrieves a Collaborator entity along with its associated subscriptions in a single query.
     * @param username The username of the collaborator.
     */
    public Collaborator findWithSubscriptions(String username) throws MyEntityNotFoundException {
        try {
            return entityManager.createQuery(
                            "SELECT c FROM Collaborator c LEFT JOIN FETCH c.subscriptions WHERE c.username = :username",
                            Collaborator.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            throw new MyEntityNotFoundException("Collaborator " + username + " not found");
        }
    }

    /**
     * Search for users by username or name.
     * Returns users whose username or name contains the search query (case-insensitive).
     * @param query The search query string
     * @param limit Maximum number of results to return
     * @return List of matching Collaborator entities
     */
    public List<Collaborator> searchUsers(String query, int limit) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }
        String searchPattern = "%" + query.trim().toLowerCase() + "%";
        return entityManager.createQuery(
                        "SELECT c FROM Collaborator c WHERE LOWER(c.username) LIKE :query OR LOWER(c.name) LIKE :query ORDER BY c.name",
                        Collaborator.class)
                .setParameter("query", searchPattern)
                .setMaxResults(limit)
                .getResultList();
    }


}
