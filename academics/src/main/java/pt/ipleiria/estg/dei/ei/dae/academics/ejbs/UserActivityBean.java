package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.UserActivityDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.*;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;

import java.util.*;
import java.util.stream.Collectors;

/**
 * EJB for aggregating user activities from multiple sources:
 * - Publications (uploads where user is an author)
 * - Comments (comments authored by user)
 * - Ratings (ratings made by user)
 * - PublicationLogs (actions performed by user)
 */
@Stateless
public class UserActivityBean {

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private CollaboratorBean collaboratorBean;

    /**
     * Get all user activities merged and sorted by timestamp (most recent first).
     *
     * @param username The username to get activities for
     * @param typeFilter Optional filter by activity type (UPLOAD, COMMENT, RATING, ACTION), null for all
     * @param page Page number (0-based)
     * @param size Page size
     * @return List of UserActivityDTO sorted by timestamp descending
     */
    public List<UserActivityDTO> getUserActivities(String username, String typeFilter, int page, int size)
            throws MyEntityNotFoundException {

        List<UserActivityDTO> allActivities = new ArrayList<>();

        // Determine which activity types to include
        boolean includeAll = typeFilter == null || typeFilter.isBlank();
        boolean includeUploads = includeAll || "UPLOAD".equalsIgnoreCase(typeFilter);
        boolean includeComments = includeAll || "COMMENT".equalsIgnoreCase(typeFilter);
        boolean includeRatings = includeAll || "RATING".equalsIgnoreCase(typeFilter);
        boolean includeActions = includeAll || "ACTION".equalsIgnoreCase(typeFilter);

        // 1. Get uploads (publications where user is an author)
        if (includeUploads) {
            List<Publication> uploads = getUploadsForUser(username);
            allActivities.addAll(UserActivityDTO.fromUploads(uploads));
        }

        // 2. Get comments by user
        if (includeComments) {
            List<Comment> comments = getCommentsForUser(username);
            allActivities.addAll(UserActivityDTO.fromComments(comments));
        }

        // 3. Get ratings by user
        if (includeRatings) {
            List<Rating> ratings = getRatingsForUser(username);
            allActivities.addAll(UserActivityDTO.fromRatings(ratings));
        }

        // 4. Get publication log actions by user
        if (includeActions) {
            List<PublicationLog> logs = getPublicationLogsForUser(username);
            // Need to fetch publication titles for each log
            for (PublicationLog log : logs) {
                String pubTitle = getPublicationTitle(log.getTargetPublicationId());
                allActivities.add(UserActivityDTO.fromPublicationLog(log, pubTitle));
            }
        }

        // Sort all activities by timestamp (most recent first)
        Collections.sort(allActivities);

        // Apply pagination
        int fromIndex = page * size;
        if (fromIndex >= allActivities.size()) {
            return new ArrayList<>();
        }
        int toIndex = Math.min(fromIndex + size, allActivities.size());

        return allActivities.subList(fromIndex, toIndex);
    }

    /**
     * Count total activities for a user (for pagination).
     */
    public long countUserActivities(String username, String typeFilter) {
        long count = 0;

        boolean includeAll = typeFilter == null || typeFilter.isBlank();
        boolean includeUploads = includeAll || "UPLOAD".equalsIgnoreCase(typeFilter);
        boolean includeComments = includeAll || "COMMENT".equalsIgnoreCase(typeFilter);
        boolean includeRatings = includeAll || "RATING".equalsIgnoreCase(typeFilter);
        boolean includeActions = includeAll || "ACTION".equalsIgnoreCase(typeFilter);

        if (includeUploads) {
            count += countUploadsForUser(username);
        }
        if (includeComments) {
            count += countCommentsForUser(username);
        }
        if (includeRatings) {
            count += countRatingsForUser(username);
        }
        if (includeActions) {
            count += countPublicationLogsForUser(username);
        }

        return count;
    }

    // ==================== QUERY METHODS ====================

    /**
     * Get publications where user is an author (uploads)
     */
    private List<Publication> getUploadsForUser(String username) {
        return entityManager.createQuery(
                        "SELECT DISTINCT p FROM Publication p " +
                                "JOIN p.authors a " +
                                "WHERE a.username = :username " +
                                "ORDER BY p.createdAt DESC", Publication.class)
                .setParameter("username", username)
                .getResultList();
    }

    private long countUploadsForUser(String username) {
        return entityManager.createQuery(
                        "SELECT COUNT(DISTINCT p) FROM Publication p " +
                                "JOIN p.authors a " +
                                "WHERE a.username = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult();
    }

    /**
     * Get comments authored by user
     */
    private List<Comment> getCommentsForUser(String username) {
        return entityManager.createQuery(
                        "SELECT c FROM Comment c " +
                                "LEFT JOIN FETCH c.publication " +
                                "WHERE c.author.username = :username " +
                                "ORDER BY c.createdAt DESC", Comment.class)
                .setParameter("username", username)
                .getResultList();
    }

    private long countCommentsForUser(String username) {
        return entityManager.createQuery(
                        "SELECT COUNT(c) FROM Comment c " +
                                "WHERE c.author.username = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult();
    }

    /**
     * Get ratings made by user
     */
    private List<Rating> getRatingsForUser(String username) {
        return entityManager.createQuery(
                        "SELECT r FROM Rating r " +
                                "LEFT JOIN FETCH r.publication " +
                                "WHERE r.user.username = :username " +
                                "ORDER BY r.createdAt DESC", Rating.class)
                .setParameter("username", username)
                .getResultList();
    }

    private long countRatingsForUser(String username) {
        return entityManager.createQuery(
                        "SELECT COUNT(r) FROM Rating r " +
                                "WHERE r.user.username = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult();
    }

    /**
     * Get publication logs (actions) performed by user
     * Excludes actions that are already tracked in other tables (uploads, comments, ratings)
     * to prevent duplication in user activity history
     */
    private List<PublicationLog> getPublicationLogsForUser(String username) {
        return entityManager.createQuery(
                        "SELECT pl FROM PublicationLog pl " +
                                "WHERE pl.username = :username " +
                                "AND pl.action NOT IN ('UPLOAD_PUBLICATION', 'ADD_COMMENT', 'ADD_RATING') " +
                                "ORDER BY pl.timestamp DESC", PublicationLog.class)
                .setParameter("username", username)
                .getResultList();
    }

    private long countPublicationLogsForUser(String username) {
        return entityManager.createQuery(
                        "SELECT COUNT(pl) FROM PublicationLog pl " +
                                "WHERE pl.username = :username " +
                                "AND pl.action NOT IN ('UPLOAD_PUBLICATION', 'ADD_COMMENT', 'ADD_RATING')", Long.class)
                .setParameter("username", username)
                .getSingleResult();
    }

    /**
     * Helper to get publication title by ID
     */
    private String getPublicationTitle(long publicationId) {
        try {
            Publication pub = entityManager.find(Publication.class, publicationId);
            if (pub != null) {
                return pub.getTitle() != null && !pub.getTitle().isEmpty()
                        ? pub.getTitle()
                        : pub.getFilename();
            }
        } catch (Exception e) {
            // Publication may have been deleted
        }
        return "Unknown Publication";
    }

    /**
     * Get activity type statistics for a user (count per type).
     */
    public Map<String, Long> getActivityStats(String username) {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("UPLOAD", countUploadsForUser(username));
        stats.put("COMMENT", countCommentsForUser(username));
        stats.put("RATING", countRatingsForUser(username));
        stats.put("ACTION", countPublicationLogsForUser(username));
        stats.put("TOTAL", stats.values().stream().mapToLong(Long::longValue).sum());
        return stats;
    }
}
