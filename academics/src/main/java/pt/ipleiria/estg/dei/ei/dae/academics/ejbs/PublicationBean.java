package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.hibernate.Hibernate;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Collaborator;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Comment;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Publication;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.ScientificArea;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Tag;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.AlreadyInDesiredStateException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Stateless
public class PublicationBean {
    private static final String UPLOAD_DIR = "/tmp/uploads";
    @EJB
    private CollaboratorBean collaboratorBean;
    @EJB
    private PublicationLogBean publicationLogBean;
    @EJB
    private TagBean tagBean;
    @EJB
    private TagNotificationBean tagNotificationBean;
    @PersistenceContext
    private EntityManager entityManager;
    public void create(String filename, String username, InputStream stream, String title, List<Long> tagIds, Boolean confidential)
            throws MyEntityNotFoundException, IOException {
        create(filename, username, stream, title, tagIds, confidential, null);
    }

    public void create(String filename, String username, InputStream stream, String title, List<Long> tagIds, Boolean confidential, List<String> coAuthorUsernames)
            throws MyEntityNotFoundException, IOException {
        var collaborator = collaboratorBean.find(username);
        var targetDirectoryPath = Paths.get(UPLOAD_DIR, username);
        if (!Files.exists(targetDirectoryPath)) {
            Files.createDirectories(targetDirectoryPath);
        }
        var targetFilePath = targetDirectoryPath
                .resolve("file_" + UUID.randomUUID());
        Files.copy(stream, targetFilePath, StandardCopyOption.REPLACE_EXISTING);
        var publication = new Publication(filename, targetFilePath.toString(),title);
        publication.setConfidential(confidential != null ? confidential : false);
        publication.setOriginalUploader(username); // Set the original uploader
        entityManager.persist(publication);
        entityManager.flush(); // Ensure publication ID is generated
        String displayTitle = publication.getTitle();
        if (displayTitle == null || displayTitle.isBlank()) {
            displayTitle = publication.getFilename();
        }
        
        // Add tags to publication and notify subscribers
        if (tagIds != null && !tagIds.isEmpty()) {
            for (Long tagId : tagIds) {
                if (tagId == null) {
                    continue;
                }
                Tag tag;
                try {
                    tag = tagBean.findWithSubscribers(tagId);
                } catch (MyEntityNotFoundException e) {
                    continue;
                }
                publication.addTag(tag);
                // Notify subscribers of new publication with this tag (exclude the creator)
                tagNotificationBean.notifyNewPublicationWithTag(
                    tag, 
                    displayTitle,
                    publication.getId(), 
                    username
                );
            }
        }
        
        publicationLogBean.logAction(username,"UPLOAD_PUBLICATION",publication.getId(),"A new publication was added:   " + publication.getFilename());
        collaborator.addPublication(publication);

        // Add co-authors if provided
        if (coAuthorUsernames != null && !coAuthorUsernames.isEmpty()) {
            for (String coAuthorUsername : coAuthorUsernames) {
                if (coAuthorUsername == null || coAuthorUsername.isBlank() || coAuthorUsername.equals(username)) {
                    continue; // Skip empty, null, or the uploader themselves
                }
                try {
                    Collaborator coAuthor = collaboratorBean.find(coAuthorUsername);
                    coAuthor.addPublication(publication);
                    publicationLogBean.logAction(username, "ADD_AUTHOR", publication.getId(), 
                            "Co-author added during upload: " + coAuthor.getName() + " (" + coAuthorUsername + ")");
                } catch (Exception e) {
                    // Skip invalid usernames silently
                }
            }
        }
    }
    public Publication find(Long id) throws MyEntityNotFoundException {
        var publication = entityManager.find(Publication.class, id);
        if (publication == null)
            throw new MyEntityNotFoundException("Publication " + id + "not found");
        Hibernate.initialize(publication.getTags());
        Hibernate.initialize(publication.getComments());
        Hibernate.initialize(publication.getRatings());
        Hibernate.initialize(publication.getAuthors());
        return publication;
    }
    public List<Publication> getUserDocuments(String username) {
        EntityGraph<?> graph = entityManager.getEntityGraph("Publication.withDetails");
        
        return entityManager
                .createNamedQuery("getPublications", Publication.class)
                .setParameter("username", username)
                .setHint("jakarta.persistence.fetchgraph", graph)
                .getResultList();
    }
    public Tag addTag(Long publicationId, long tagId, String username)
            throws MyEntityNotFoundException, MyEntityExistsException {
        //verifica a publicação se existe
        Publication publication = entityManager.find(Publication.class, publicationId);
        if (publication == null)
            throw new MyEntityNotFoundException("Publication " + publicationId + " not found");

        //Verifica se tag existe sequer e load subscribers
        Tag tag = tagBean.findWithSubscribers(tagId);
        // verifica se a tag já existe na publicação
        boolean exists = publication.getTags().stream()
                .anyMatch(t -> t.getId()== tagId);
        if (exists)
            throw new MyEntityExistsException("Tag already exists for this publication");
        // Only call one side - addTag already synchronizes both sides
        publication.addTag(tag);
        publicationLogBean.logAction(username,"ADD_TAG",publicationId,"Publication got a new tag added:  " + tag.getName());
        
        // Notify subscribers (exclude the user who added the tag)
        String displayTitle = publication.getTitle();
        if (displayTitle == null || displayTitle.isBlank()) {
            displayTitle = publication.getFilename();
        }
        tagNotificationBean.notifyTagAddedToPublication(
            tag,
            displayTitle,
            publicationId,
            username
        );
        
        return tag;
    }

    public void removeTag(Long publicationId, Long tagId, String username)
            throws MyEntityNotFoundException, MyEntityExistsException {

        Publication publication = entityManager.find(Publication.class, publicationId);
        if (publication == null)
            throw new MyEntityNotFoundException("Publication " + publicationId + " not found");


        // verifica se a tag já existe na publicação
        Tag tag = publication.getTags().stream()
                .filter(t ->  t.getId() == tagId)
                .findFirst()
                .orElse(null);
        if (tag==null)
            throw new MyEntityNotFoundException("Tag doesnt exists for this publication");
        
        // Load subscribers before removing
        Tag tagWithSubscribers = tagBean.findWithSubscribers(tagId);
        
        publicationLogBean.logAction(username,"REMOVE_TAG",publicationId,"Publication got a tag removed:  " + tag.getName());
        // Only call one side - removeTag already synchronizes both sides
        publication.removeTag(tag);
        
        // Notify subscribers (exclude the user who removed the tag)
        String displayTitle = publication.getTitle();
        if (displayTitle == null || displayTitle.isBlank()) {
            displayTitle = publication.getFilename();
        }
        tagNotificationBean.notifyTagRemovedFromPublication(
            tagWithSubscribers,
            displayTitle,
            publicationId,
            username
        );
    }
    //Isto adiciona o comentário à publicação
    public void addComment(Long publicationId, String text) throws MyEntityNotFoundException {
        Publication publication = entityManager.find(Publication.class, publicationId);
        if (publication == null)
            throw new MyEntityNotFoundException("Publication " + publicationId + " not found");
        Comment comment = new Comment(text,publication,null);


        publication.addComment(comment);
    }

    public List<Publication> findAll() {
        // remember, maps to: “SELECT t FROM Tag s ORDER BY t.name”
        return entityManager.createNamedQuery("getAllPublications", Publication.class).getResultList();
    }
    public List<Publication> searchPublications(
            List<String> tags,
            String author,
            Boolean mine,
            String sortBy,
            String order,
            String username,
            Boolean isCollaborator,
            Boolean isStaff,
            int page,
            int size,
            String title,
            String scientificArea) {
        sortBy = switch (sortBy) {
            case "title", "createdAt", "updatedAt","averageRating","ratingCount","commentCount" -> sortBy;
            default -> "filename";
        };

        order = "DESC".equalsIgnoreCase(order) ? "DESC" : "ASC";

    /* ======================================================
       PASSO 1 — QUERY DE IDS (PAGINADA, SEM JOINS)
       ====================================================== */
        String jpqlIds;
        if (mine && username != null) {
            // User wants their own publications only
            jpqlIds = """
        SELECT p.id
        FROM Publication p
        WHERE EXISTS (
            SELECT a2 FROM p.authors a2
            WHERE a2.username = :username
        )
    """;
        } else if (isStaff) {
            // Staff (Admin/Responsible) can see all publications
            jpqlIds = """
        SELECT p.id
        FROM Publication p
        WHERE 1=1
    """;
        } else if (isCollaborator && username != null) {
            // Collaborators can see visible publications + their own
            jpqlIds = """
        SELECT p.id
        FROM Publication p
        WHERE (
            p.visible = true
            OR EXISTS (
                SELECT a2 FROM p.authors a2
                WHERE a2.username = :username
            )
        )
    """;
        } else {
            // Anonymous users can only see visible and non-confidential publications
            jpqlIds = """
        SELECT p.id
        FROM Publication p
        WHERE p.visible = true
          AND (p.confidential = false OR p.confidential IS NULL)
    """;
        }


        if (tags != null && !tags.isEmpty()) {
            jpqlIds += """
        AND (
             SELECT COUNT(DISTINCT t.name)
             FROM p.tags t
             WHERE t.name IN :tags
         ) = :tagCount
    """;
        }

        if (author != null && !author.isBlank()) {
            jpqlIds += """
            AND EXISTS (
                SELECT a FROM p.authors a
                WHERE LOWER(a.username) LIKE LOWER(:author)
                   OR LOWER(a.name) LIKE LOWER(:author)
            )
        """;
        }

        if(title != null && !title.isBlank()) {
            jpqlIds += """
            AND (LOWER(p.title) LIKE LOWER(:title))
            """;
        }

        if (scientificArea != null && !scientificArea.isBlank()) {
            ScientificArea area = ScientificArea.fromDisplayName(scientificArea);
            jpqlIds += """
            AND EXISTS (
                SELECT t FROM p.tags t
                WHERE t.scientificArea = :scientificArea
            )
            """;
        }

        jpqlIds += " ORDER BY p." + sortBy + " " + order;

        TypedQuery<Long> idQuery = entityManager.createQuery(jpqlIds, Long.class)
                .setFirstResult(page * size)
                .setMaxResults(size);

        if (username != null && (mine || (isCollaborator && !isStaff))) {
            idQuery.setParameter("username", username);
        }

        if (tags != null && !tags.isEmpty()) {
            idQuery.setParameter("tags", tags);
            idQuery.setParameter("tagCount",(long)tags.size());
        }
        if (author != null && !author.isBlank()) {
            idQuery.setParameter("author", "%" + author + "%");
        }
        if(title != null && !title.isBlank()) {
            idQuery.setParameter("title", "%" + title + "%");
        }
        if (scientificArea != null && !scientificArea.isBlank()) {
            ScientificArea area = ScientificArea.fromDisplayName(scientificArea);
            idQuery.setParameter("scientificArea", area);
        }

        List<Long> ids = idQuery.getResultList();

        if (ids.isEmpty()) {
            return List.of();
        }

    /* ======================================================
       PASSO 2 — QUERY FINAL (ENTIDADES + RELAÇÕES)
       ====================================================== */

        EntityGraph<?> graph =
                entityManager.getEntityGraph("Publication.withDetails");

        TypedQuery<Publication> query = entityManager.createQuery("""
        SELECT DISTINCT p
        FROM Publication p
        LEFT JOIN FETCH p.tags
        LEFT JOIN FETCH p.authors
        WHERE p.id IN :ids
        ORDER BY p.""" + sortBy + " " + order,
                Publication.class
        );

        query.setParameter("ids", ids);
        query.setHint("jakarta.persistence.fetchgraph", graph);

        return query.getResultList();
    }
    public void setDisable(Long publicationId, Boolean disable, String username) throws MyEntityNotFoundException {
        Publication publication = find(publicationId);
        if (publication == null) {
            throw new MyEntityNotFoundException("Publication " + publicationId + " not found");
        }

        if(publication.getDisableComments().equals(disable)){
            throw new AlreadyInDesiredStateException("Comments are already " + (disable ? "disabled" : "enabled") + " for publication " + publicationId);
        }
        publicationLogBean.logAction(username,"ALTER_COMMENT_ENABLE_STATUS",publicationId,"Publication comment ability changed to " + (disable ? "disabled" : "enabled"));
        publication.setDisableComments(disable);

    }

    public Publication setVisible(Long publicationId, Boolean visible, String username) throws MyEntityNotFoundException {
        Publication publication = find(publicationId);
        if (publication == null) {
            throw new MyEntityNotFoundException("Publication " + publicationId + " not found");
        }

        if(publication.getVisible().equals(visible)){
            throw new AlreadyInDesiredStateException("Publication is already " + (visible ? "visible" : "invisible"));
        }

        publicationLogBean.logAction(username,"ALTER_VISIBILITY",publicationId,"Publication visibility changed to " + (visible?"visible":"invisible"));
        publication.setVisible(visible);
        return publication;

    }

    public Publication setConfidential(Long publicationId, Boolean confidential, String username) throws MyEntityNotFoundException {
        Publication publication = find(publicationId);
        if (publication == null) {
            throw new MyEntityNotFoundException("Publication " + publicationId + " not found");
        }

        Boolean currentConfidential = publication.getConfidential();
        if (currentConfidential == null) {
            currentConfidential = false;
        }
        if (currentConfidential.equals(confidential)) {
            throw new AlreadyInDesiredStateException("Publication is already " + (confidential ? "confidential" : "public"));
        }

        publicationLogBean.logAction(username, "ALTER_CONFIDENTIAL", publicationId, "Publication confidentiality changed to " + (confidential ? "confidential" : "public"));
        publication.setConfidential(confidential);
        return publication;
    }

    public List<Publication> findVisibleOrAuthoredBy(String username) {

        EntityGraph<?> graph =
                entityManager.getEntityGraph("Publication.withDetails");

        return entityManager.createQuery("""
        SELECT DISTINCT p
        FROM Publication p
        WHERE p.visible = true
           OR EXISTS (
               SELECT a
               FROM p.authors a
               WHERE a.username = :username
           )
    """, Publication.class)
                .setParameter("username", username)
                .setHint("jakarta.persistence.fetchgraph", graph)
                .getResultList();
    }

    public long totalPublicationsAvailableWithTheQuery(List<String> tags,
                                                       String author,
                                                       Boolean mine,
                                                       String username,
                                                       Boolean isCollaborator,
                                                       Boolean isStaff,
                                                       String title,
                                                       String scientificArea)
    {
        String jpqlCount;

        if (mine && username != null) {
            // User wants their own publications only
            jpqlCount = """
        SELECT COUNT(p)
        FROM Publication p
        WHERE EXISTS (
            SELECT a2 FROM p.authors a2
            WHERE a2.username = :username
        )
    """;
        } else if (isStaff) {
            // Staff (Admin/Responsible) can see all publications
            jpqlCount = """
        SELECT COUNT(p)
        FROM Publication p
        WHERE 1=1
    """;
        } else if (isCollaborator && username != null) {
            // Collaborators can see visible publications + their own
            jpqlCount = """
        SELECT COUNT(p)
        FROM Publication p
        WHERE (
            p.visible = true
            OR EXISTS (
                SELECT a2 FROM p.authors a2
                WHERE a2.username = :username
            )
        )
    """;
        } else {
            // Anonymous users can only see visible and non-confidential publications
            jpqlCount = """
        SELECT COUNT(p)
        FROM Publication p
        WHERE p.visible = true
          AND (p.confidential = false OR p.confidential IS NULL)
    """;
        }



        if (tags != null && !tags.isEmpty()) {
            jpqlCount += """
        AND (
            SELECT COUNT(DISTINCT t.name)
            FROM p.tags t
            WHERE t.name IN :tags
        ) = :tagCount
    """;
        }

        if(title != null && !title.isBlank()) {
            jpqlCount += """
            AND (LOWER(p.title) LIKE LOWER(:title))
            """;
        }

        if (author != null && !author.isBlank()) {
            jpqlCount += """
        AND EXISTS (
            SELECT a FROM p.authors a
            WHERE LOWER(a.username) LIKE LOWER(:author)
               OR LOWER(a.name) LIKE LOWER(:author)
        )
    """;
        }

        if (scientificArea != null && !scientificArea.isBlank()) {
            jpqlCount += """
            AND EXISTS (
                SELECT t FROM p.tags t
                WHERE t.scientificArea = :scientificArea
            )
            """;

        }

        TypedQuery<Long> countQuery =
                entityManager.createQuery(jpqlCount, Long.class);

        if (username != null && (mine || (isCollaborator && !isStaff))) {
            countQuery.setParameter("username", username);
        }

        if (tags != null && !tags.isEmpty()) {
            countQuery.setParameter("tags", tags);
            countQuery.setParameter("tagCount", (long) tags.size());
        }
        if (author != null && !author.isBlank()) {
            countQuery.setParameter("author", "%" + author + "%");
        }
        if(title != null && !title.isBlank()) {
            countQuery.setParameter("title", "%" + title + "%");
        }
        if (scientificArea != null && !scientificArea.isBlank()) {
            ScientificArea area = ScientificArea.fromDisplayName(scientificArea);
            countQuery.setParameter("scientificArea", area);
        }

        long total = countQuery.getSingleResult();

        return total;
    }


    public Publication update(Long publicationId, String title, String username) throws MyEntityNotFoundException {
        Publication publication = find(publicationId);
        if (publication == null) {
            throw new MyEntityNotFoundException("Publication " + publicationId + " not found");
        }

        String oldTitle = publication.getTitle();
        publication.setTitle(title);
        
        // Log the title change
        String oldTitleDisplay = (oldTitle == null || oldTitle.isBlank()) ? "(empty)" : oldTitle;
        String newTitleDisplay = (title == null || title.isBlank()) ? "(empty)" : title;
        publicationLogBean.logAction(username, "ALTER_TITLE", publicationId, 
                "Title changed from '" + oldTitleDisplay + "' to '" + newTitleDisplay + "'");
        
        return publication;
    }

    /**
     * Add an author (collaborator) to a publication.
     * @param publicationId ID of the publication
     * @param authorUsername Username of the collaborator to add as author
     * @param performedBy Username of the user performing the action (for logging)
     * @throws MyEntityNotFoundException if publication or collaborator not found
     * @throws MyEntityExistsException if user is already an author
     */
    public void addAuthor(Long publicationId, String authorUsername, String performedBy) 
            throws MyEntityNotFoundException, MyEntityExistsException {
        Publication publication = find(publicationId);
        if (publication == null) {
            throw new MyEntityNotFoundException("Publication " + publicationId + " not found");
        }

        Collaborator collaborator = collaboratorBean.find(authorUsername);
        if (collaborator == null) {
            throw new MyEntityNotFoundException("User " + authorUsername + " not found");
        }

        // Check if already an author
        boolean isAlreadyAuthor = publication.getAuthors().stream()
                .anyMatch(a -> a.getUsername().equals(authorUsername));
        if (isAlreadyAuthor) {
            throw new MyEntityExistsException("User " + authorUsername + " is already an author of this publication");
        }

        // Add the author (bidirectional relationship)
        collaborator.addPublication(publication);
        
        publicationLogBean.logAction(performedBy, "ADD_AUTHOR", publicationId, 
                "Author added: " + collaborator.getName() + " (" + authorUsername + ")");
    }

    /**
     * Remove an author from a publication.
     * Business rules:
     * - Cannot remove if it would leave zero authors
     * - Cannot remove the original uploader
     * @param publicationId ID of the publication
     * @param authorUsername Username of the author to remove
     * @param performedBy Username of the user performing the action (for logging)
     * @throws MyEntityNotFoundException if publication or author not found
     * @throws IllegalStateException if removal would violate business rules
     */
    public void removeAuthor(Long publicationId, String authorUsername, String performedBy) 
            throws MyEntityNotFoundException, IllegalStateException {
        Publication publication = find(publicationId);
        if (publication == null) {
            throw new MyEntityNotFoundException("Publication " + publicationId + " not found");
        }

        // Check if the user is actually an author
        Collaborator authorToRemove = publication.getAuthors().stream()
                .filter(a -> a.getUsername().equals(authorUsername))
                .findFirst()
                .orElse(null);
        
        if (authorToRemove == null) {
            throw new MyEntityNotFoundException("User " + authorUsername + " is not an author of this publication");
        }

        // Business rule: Cannot remove the original uploader
        if (authorUsername.equals(publication.getOriginalUploader())) {
            throw new IllegalStateException("Cannot remove the original uploader from the publication");
        }

        // Business rule: Must keep at least one author
        if (publication.getAuthors().size() <= 1) {
            throw new IllegalStateException("Cannot remove the last author. A publication must have at least one author.");
        }

        // Remove the author (bidirectional relationship)
        publication.removeAuthor(authorToRemove);
        
        publicationLogBean.logAction(performedBy, "REMOVE_AUTHOR", publicationId, 
                "Author removed: " + authorToRemove.getName() + " (" + authorUsername + ")");
    }
}
