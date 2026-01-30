package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Collaborator;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Publication;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Rating;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;

@Stateless
public class RatingBean {

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private PublicationBean publicationBean;

    @EJB
    private CollaboratorBean collaboratorBean;

    /**
     * Creates or updates a rating for a publication by a user.
     * Each user can only have one rating per publication.
     */
    public Rating createOrUpdate(Long publicationId, String username, int value)
            throws MyEntityNotFoundException {

        if (value < 1 || value > 5) {
            throw new IllegalArgumentException("Rating value must be between 1 and 5");
        }

        Publication publication = publicationBean.find(publicationId);
        Collaborator user = collaboratorBean.find(username);

        // Check if user already rated this publication
        Rating existingRating = findByPublicationAndUser(publicationId, username);

        if (existingRating != null) {
            // Update existing rating
            existingRating.setValue(value);
            updatePublicationStats(publication);
            return existingRating;
        } else {
            // Create new rating
            Rating rating = new Rating(value, publication, user);
            publication.addRating(rating);
            entityManager.persist(rating);
            updatePublicationStats(publication);
            return rating;
        }
    }

    public Rating findByPublicationAndUser(Long publicationId, String username) {
        try {
            return entityManager.createNamedQuery("Rating.findByPublicationAndUser", Rating.class)
                    .setParameter("publicationId", publicationId)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public Double getAverageRating(Long publicationId) {
        try {
            Double averageRating = entityManager.createNamedQuery("Rating.getAverageByPublication", Double.class)
                    .setParameter("publicationId", publicationId)
                    .getSingleResult();
            Publication publication = publicationBean.find(publicationId);
            publication.setAverageRating(averageRating);

            return averageRating;
        } catch (NoResultException e) {
            return null;
        } catch (MyEntityNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public Long getRatingCount(Long publicationId) throws MyEntityNotFoundException {
        try {
            Long ratingCount = entityManager.createNamedQuery("Rating.getCountByPublication", Long.class)
                    .setParameter("publicationId", publicationId)
                    .getSingleResult();
            Publication publication = publicationBean.find(publicationId);
            publication.setRatingCount(ratingCount);
            return ratingCount;
        } catch (NoResultException e) {
            return null;
        } catch (MyEntityNotFoundException e) {
            throw new RuntimeException(e);
        }

    }

    public Rating find(Long ratingId) throws MyEntityNotFoundException {
        Rating rating = entityManager.find(Rating.class, ratingId);
        if (rating == null) {
            throw new MyEntityNotFoundException("Rating " + ratingId + " not found");
        }
        return rating;
    }

    public void delete(Long ratingId) throws MyEntityNotFoundException {
        Rating rating = find(ratingId);
        Publication publication = rating.getPublication();
        entityManager.remove(rating);
        updatePublicationStats(publication);
    }

    /**
     * Delete a user's rating for a specific publication.
     */
    public void deleteByPublicationAndUser(Long publicationId, String username) throws MyEntityNotFoundException {
        Rating rating = findByPublicationAndUser(publicationId, username);
        if (rating == null) {
            throw new MyEntityNotFoundException("Rating not found for publication " + publicationId + " and user " + username);
        }
        Publication publication = rating.getPublication();
        entityManager.remove(rating);
        updatePublicationStats(publication);
    }

    /**
     * Updates the averageRating and ratingCount fields of a publication.
     * Uses database queries to ensure consistency.
     */
    private void updatePublicationStats(Publication publication) {
        Long pubId = publication.getId();
        
        Double avg = entityManager.createQuery(
            "SELECT AVG(r.value) FROM Rating r WHERE r.publication.id = :pubId", Double.class)
            .setParameter("pubId", pubId)
            .getSingleResult();
        
        Long count = entityManager.createQuery(
            "SELECT COUNT(r) FROM Rating r WHERE r.publication.id = :pubId", Long.class)
            .setParameter("pubId", pubId)
            .getSingleResult();
        
        publication.setAverageRating(avg != null ? avg : 0.0);
        publication.setRatingCount(count != null ? count : 0);
    }
}
