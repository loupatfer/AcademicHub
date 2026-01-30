package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Administrator;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.academics.security.Hasher;

import java.util.List;

@Stateless
public class AdministratorBean {
    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private AuditLogBean auditLogBean;

    /**
     * Create a new administrator.
     * @throws IllegalArgumentException if username already exists
     */
    public Administrator create(String username, String password, String name, String email) {
        if (entityManager.find(Administrator.class, username) != null) {
            throw new IllegalArgumentException("Administrator with username '" + username + "' already exists");
        }
        
        Administrator administrator = new Administrator(username, Hasher.hash(password), name, email);
        entityManager.persist(administrator);
        // Removed unnecessary flush() - JPA auto-flushes at transaction commit
        return administrator;
    }

    /**
     * Find an administrator by username.
     * @return Administrator or null if not found
     */
    public Administrator find(String username) {
        return entityManager.find(Administrator.class, username);
    }

    /**
     * Find an administrator by username, throwing exception if not found.
     * @throws MyEntityNotFoundException if administrator doesn't exist
     */
    public Administrator findOrFail(String username) throws MyEntityNotFoundException {
        Administrator admin = find(username);
        if (admin == null) {
            throw new MyEntityNotFoundException("Administrator '" + username + "' not found");
        }
        return admin;
    }

    /**
     * Find all administrators.
     */
    public List<Administrator> findAll() {
        return entityManager.createQuery(
                "SELECT a FROM Administrator a ORDER BY a.name", Administrator.class)
                .getResultList();
    }

    /**
     * Update an existing administrator.
     * Only updates fields that are provided (non-null and non-blank).
     * Password is only re-hashed if a new password is provided.
     * 
     * @param username The administrator's username (cannot be changed)
     * @param password New password (optional - pass null to keep existing)
     * @param name New name (optional - pass null to keep existing)
     * @param email New email (optional - pass null to keep existing)
     * @throws MyEntityNotFoundException if administrator doesn't exist
     */
    public Administrator update(String username, String password, String name, String email) 
            throws MyEntityNotFoundException {
        Administrator admin = findOrFail(username);
        
        // Only hash and update password if a new one is provided
        if (password != null && !password.isBlank()) {
            admin.setPassword(Hasher.hash(password));
        }
        
        // Only update name if provided
        if (name != null && !name.isBlank()) {
            admin.setName(name);
        }
        
        // Only update email if provided
        if (email != null && !email.isBlank()) {
            admin.setEmail(email);
        }
        
        // No need for persist() - entity is already managed
        // No need for flush() - JPA auto-flushes at transaction commit
        return admin;
    }

    /**
     * Count total administrators.
     */
    public long count() {
        return entityManager.createQuery(
                "SELECT COUNT(a) FROM Administrator a", Long.class)
                .getSingleResult();
    }

    /**
     * Count active administrators.
     */
    public long countActive() {
        return entityManager.createQuery(
                "SELECT COUNT(a) FROM Administrator a WHERE a.active = true", Long.class)
                .getSingleResult();
    }
}
