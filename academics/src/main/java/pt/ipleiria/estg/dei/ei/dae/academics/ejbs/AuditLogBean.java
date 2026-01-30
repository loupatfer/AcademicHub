package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.AuditLog;

import java.util.List;

/**
 * EJB for managing audit log entries.
 * Records all administrative actions for accountability and tracking.
 */
@Stateless
public class AuditLogBean {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Creates a new audit log entry with IP address.
     */
    public AuditLog logAction(String adminUsername, String action, String targetUsername, 
                              String details, String ipAddress) {
        AuditLog log = new AuditLog();
        log.setAdminUsername(adminUsername);
        log.setAction(action);
        log.setTargetUsername(targetUsername);
        log.setDetails(details);
        log.setIpAddress(ipAddress);
        entityManager.persist(log);
        return log;
    }

    /**
     * Creates a new audit log entry (backward compatible - no IP).
     */
    public AuditLog logAction(String adminUsername, String action, String targetUsername, String details) {
        return logAction(adminUsername, action, targetUsername, details, null);
    }

    /**
     * Find all audit logs with pagination, ordered by most recent first.
     */
    public List<AuditLog> findAll(int page, int size) {
        return entityManager.createNamedQuery("AuditLog.findAll", AuditLog.class)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }

    /**
     * Find all audit logs without pagination (backward compatible).
     */
    public List<AuditLog> findAll() {
        return entityManager.createNamedQuery("AuditLog.findAll", AuditLog.class)
                .getResultList();
    }

    /**
     * Count total audit logs.
     */
    public long countAll() {
        return entityManager.createQuery("SELECT COUNT(a) FROM AuditLog a", Long.class)
                .getSingleResult();
    }

    /**
     * Find audit logs with combined filters (AND logic) and pagination.
     * All filters are optional and applied together when provided.
     */
    public List<AuditLog> findWithFilters(String adminFilter, String targetFilter, 
                                          String actionFilter, int page, int size) {
        StringBuilder jpql = new StringBuilder("SELECT a FROM AuditLog a WHERE 1=1");
        
        if (adminFilter != null && !adminFilter.isBlank()) {
            jpql.append(" AND a.adminUsername = :admin");
        }
        if (targetFilter != null && !targetFilter.isBlank()) {
            jpql.append(" AND a.targetUsername = :target");
        }
        if (actionFilter != null && !actionFilter.isBlank()) {
            jpql.append(" AND a.action = :action");
        }
        jpql.append(" ORDER BY a.timestamp DESC");
        
        TypedQuery<AuditLog> query = entityManager.createQuery(jpql.toString(), AuditLog.class);
        
        if (adminFilter != null && !adminFilter.isBlank()) {
            query.setParameter("admin", adminFilter);
        }
        if (targetFilter != null && !targetFilter.isBlank()) {
            query.setParameter("target", targetFilter);
        }
        if (actionFilter != null && !actionFilter.isBlank()) {
            query.setParameter("action", actionFilter);
        }
        
        return query.setFirstResult(page * size)
                    .setMaxResults(size)
                    .getResultList();
    }

    /**
     * Count audit logs with combined filters.
     */
    public long countWithFilters(String adminFilter, String targetFilter, String actionFilter) {
        StringBuilder jpql = new StringBuilder("SELECT COUNT(a) FROM AuditLog a WHERE 1=1");
        
        if (adminFilter != null && !adminFilter.isBlank()) {
            jpql.append(" AND a.adminUsername = :admin");
        }
        if (targetFilter != null && !targetFilter.isBlank()) {
            jpql.append(" AND a.targetUsername = :target");
        }
        if (actionFilter != null && !actionFilter.isBlank()) {
            jpql.append(" AND a.action = :action");
        }
        
        TypedQuery<Long> query = entityManager.createQuery(jpql.toString(), Long.class);
        
        if (adminFilter != null && !adminFilter.isBlank()) {
            query.setParameter("admin", adminFilter);
        }
        if (targetFilter != null && !targetFilter.isBlank()) {
            query.setParameter("target", targetFilter);
        }
        if (actionFilter != null && !actionFilter.isBlank()) {
            query.setParameter("action", actionFilter);
        }
        
        return query.getSingleResult();
    }

    /**
     * Find audit logs by the admin who performed the action.
     */
    public List<AuditLog> findByAdmin(String adminUsername) {
        return entityManager.createNamedQuery("AuditLog.findByAdmin", AuditLog.class)
                .setParameter("adminUsername", adminUsername)
                .getResultList();
    }

    /**
     * Find audit logs for a specific target user.
     */
    public List<AuditLog> findByTarget(String targetUsername) {
        return entityManager.createNamedQuery("AuditLog.findByTarget", AuditLog.class)
                .setParameter("targetUsername", targetUsername)
                .getResultList();
    }

    /**
     * Find audit logs by action type.
     */
    public List<AuditLog> findByAction(String action) {
        return entityManager.createNamedQuery("AuditLog.findByAction", AuditLog.class)
                .setParameter("action", action)
                .getResultList();
    }
}
