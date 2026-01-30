package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.PublicationLog;

import java.util.List;

@Stateless
public class PublicationLogBean {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Creates Publication Log
     * @param username
     * @param action
     * @param targetPublicationId
     * @param details
     * @param ipAddress
     * @return
     */
    public PublicationLog logAction(String username, String action, long targetPublicationId,
                                    String details, String ipAddress) {
        PublicationLog log = new PublicationLog();
        log.setUsername(username);
        log.setAction(action);
        log.setTargetPublicationId(targetPublicationId);
        log.setDetails(details);
        log.setIpAddress(ipAddress);
        entityManager.persist(log);
        return log;
    }

    public PublicationLog logAction(String username, String action, long targetPublicationId, String details) {
        return logAction(username, action, targetPublicationId, details, null);
    }

    public List<PublicationLog> findAll() {
        return entityManager.createNamedQuery("PublicationLog.findAll", PublicationLog.class)
                .getResultList();
    }

    /**
     * Count total publication logs.
     */
    public long countAll() {
        return entityManager.createQuery("SELECT COUNT(p) FROM PublicationLog p", Long.class)
                .getSingleResult();
    }

    /**
     * Find publication logs with combined filters (AND logic) and pagination.
     * All filters are optional and applied together when provided.
     */
    public List<PublicationLog> findWithFilters(String userFilter, Long targetPublicationFilter,
                                                String actionFilter, int page, int size) {
        StringBuilder jpql = new StringBuilder("SELECT p FROM PublicationLog p WHERE 1=1");

        if (userFilter != null && !userFilter.isBlank()) {
            jpql.append(" AND p.username = :username");
        }
        if (targetPublicationFilter != null) {
            jpql.append(" AND p.targetPublicationId= :targetPublicationId");
        }
        if (actionFilter != null && !actionFilter.isBlank()) {
            jpql.append(" AND p.action = :action");
        }
        jpql.append(" ORDER BY p.timestamp DESC");

        TypedQuery<PublicationLog> query = entityManager.createQuery(jpql.toString(), PublicationLog.class);

        if (userFilter != null && !userFilter.isBlank()) {
            query.setParameter("username", userFilter);
        }
        if (targetPublicationFilter != null) {
            query.setParameter("targetPublicationId", targetPublicationFilter);
        }
        if (actionFilter != null && !actionFilter.isBlank()) {
            query.setParameter("action", actionFilter);
        }

        return query.setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }

    /**
     * Count publication logs with combined filters.
     */
    public long countWithFilters(String userFilter, Long targetPublicationFilter, String actionFilter) {
        StringBuilder jpql = new StringBuilder("SELECT COUNT(p) FROM PublicationLog p WHERE 1=1");

        if (userFilter != null && !userFilter.isBlank()) {
            jpql.append(" AND p.username = :username");
        }
        if (targetPublicationFilter != null) {
            jpql.append(" AND p.targetPublicationId= :targetPublicationId");
        }
        if (actionFilter != null && !actionFilter.isBlank()) {
            jpql.append(" AND p.action = :action");
        }
        TypedQuery<Long> query = entityManager.createQuery(jpql.toString(), Long.class);

        if (userFilter != null && !userFilter.isBlank()) {
            query.setParameter("username", userFilter);
        }
        if (targetPublicationFilter != null) {
            query.setParameter("targetPublicationId", targetPublicationFilter);
        }
        if (actionFilter != null && !actionFilter.isBlank()) {
            query.setParameter("action", actionFilter);
        }

        return query.getSingleResult();
    }

    /**
     * Find publication logs by the user who performed the action.
     */
    public List<PublicationLog> findByUser(String username) {
        return entityManager.createNamedQuery("PublicationLog.findByUser", PublicationLog.class)
                .setParameter("username", username)
                .getResultList();
    }

    /**
     * Find publication logs for a specific target publication.
     */
    public List<PublicationLog> findByTarget(long targetPublicationId) {
        return entityManager.createNamedQuery("PublicationLog.findByPublication", PublicationLog.class)
                .setParameter("targetPublicationId", targetPublicationId)
                .getResultList();
    }

    /**
     * Find publication logs by action type.
     */
    public List<PublicationLog> findByAction(String action) {
        return entityManager.createNamedQuery("PublicationLog.findByAction", PublicationLog.class)
                .setParameter("action", action)
                .getResultList();
    }



}
