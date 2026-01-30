package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.ForbiddenException;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Collaborator;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Comment;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Publication;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.AlreadyInDesiredStateException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;

import java.util.Collection;

@Stateless
public class CommentBean {

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private PublicationBean publicationBean;

    @EJB
    private CollaboratorBean collaboratorBean;

    @EJB
    private PublicationLogBean publicationLogBean;

    public Comment create(Long publicationId, String username, String text)
            throws MyEntityNotFoundException, ForbiddenException {

        Publication publication = publicationBean.find(publicationId);
        if(Boolean.TRUE.equals(publication.getDisableComments())){
            throw new ForbiddenException("This publication has comments disabled");
        }
        Collaborator author = collaboratorBean.find(username);

        Comment comment = new Comment(text, publication, author);
        //The commented lines are the previous work where the create would set, instead of setting, the add commen
        //Long commentCount = publication.getCommentCount();

        publication.addComment(comment);

        //publication.setCommentCount(commentCount+1);
        entityManager.persist(comment);
        publicationLogBean.logAction(username,"ADD_COMMENT",publicationId,"A comment was added with the following id:" + comment.getId());
        return comment;
    }

    public Collection<Comment> getCommentsByPublication(Long publicationId)
            throws MyEntityNotFoundException {

        Publication publication = entityManager.createQuery(
                        "SELECT p FROM Publication p " +
                                "LEFT JOIN FETCH p.comments c " +
                                "LEFT JOIN FETCH c.author " +
                                "WHERE p.id = :id", Publication.class)
                .setParameter("id", publicationId)
                .getSingleResult();

        return publication.getComments();
    }
    /*
    public Long getCommentsCountByPublication(Long publicationId)
            throws MyEntityNotFoundException {
        try {
            Long commentCount = entityManager.createNamedQuery("Comment.getCountByPublication", Long.class)
                    .setParameter("publicationId", publicationId)
                    .getSingleResult();
            Publication publication = publicationBean.find(publicationId);
            publication.setCommentCount(commentCount);
            return commentCount;
        } catch (NoResultException e) {
            return null;
        } catch (MyEntityNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

     */

    public Comment find(Long commentId) throws MyEntityNotFoundException {
        Comment comment = entityManager.find(Comment.class, commentId);
        if (comment == null) {
            throw new MyEntityNotFoundException("Comment " + commentId + " not found");
        }
        return comment;
    }

    public void delete(Long commentId) throws MyEntityNotFoundException {
        Comment comment = find(commentId);
        Publication publication = comment.getPublication();
        publication.removeComment(comment);
        entityManager.remove(comment);

    }
    public void setVisible(Long commentId, Boolean visible) throws MyEntityNotFoundException {
        Comment comment = find(commentId);
        if (comment == null) {
            throw new MyEntityNotFoundException("Comment " + commentId + " not found");
        }

        if(comment.getVisible().equals(visible)){
            throw new AlreadyInDesiredStateException("Comment " + commentId + " is already "+ (visible?"visible":"not visible"));
        }
        comment.setVisible(visible);

    }
}
