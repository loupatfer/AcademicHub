package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.*;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.academics.security.Hasher;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.time.LocalDateTime;
import jakarta.mail.MessagingException;

@Stateless
public class UserBean {
    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private AuditLogBean auditLogBean;
    
    @EJB
    private EmailBean emailBean;

    public User find(String username) {
        return entityManager.find(User.class, username);
    }

    public User findOrFail(String username) throws MyEntityNotFoundException {
        User user = find(username);
        if (user == null) {
            throw new MyEntityNotFoundException("User " + username + " not found");
        }
        return user;
    }

    public boolean canLogin(String username, String password) {
        var user = find(username);
        // Also check if user is active
        if (user == null || !Boolean.TRUE.equals(user.getActive())) {
            return false;
        }
        return Hasher.verify(password, user.getPassword());
    }

    // ==================== FIND ALL METHODS ====================

    /**
     * Find all users with pagination.
     */
    public List<User> findAll(int page, int size) {
        return entityManager.createQuery("SELECT u FROM User u ORDER BY u.name", User.class)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }

    /**
     * Find all users without pagination (backward compatible).
     */
    public List<User> findAll() {
        return entityManager.createQuery("SELECT u FROM User u ORDER BY u.name", User.class)
                .getResultList();
    }

    /**
     * Count total users.
     */
    public long countAll() {
        return entityManager.createQuery("SELECT COUNT(u) FROM User u", Long.class)
                .getSingleResult();
    }

    // ==================== FIND BY ROLE METHODS ====================

    /**
     * Find all users of a specific role/type with pagination.
     * Uses TYPE() to get exact type, not including subclasses.
     */
    public List<User> findAllByRole(String role, int page, int size) {
        Class<? extends User> entityClass = getEntityClass(role);
        
        // For exact type matching (excluding subclasses), we use TYPE()
        return entityManager.createQuery(
                "SELECT u FROM User u WHERE TYPE(u) = :type ORDER BY u.name", User.class)
                .setParameter("type", entityClass)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }

    /**
     * Find all users of a specific role/type without pagination (backward compatible).
     */
    public List<User> findAllByRole(String role) {
        Class<? extends User> entityClass = getEntityClass(role);
        
        return entityManager.createQuery(
                "SELECT u FROM User u WHERE TYPE(u) = :type ORDER BY u.name", User.class)
                .setParameter("type", entityClass)
                .getResultList();
    }

    /**
     * Count users by role.
     */
    public long countByRole(String role) {
        Class<? extends User> entityClass = getEntityClass(role);
        
        return entityManager.createQuery(
                "SELECT COUNT(u) FROM User u WHERE TYPE(u) = :type", Long.class)
                .setParameter("type", entityClass)
                .getSingleResult();
    }

    /**
     * Get the entity class for a role string.
     */
    private Class<? extends User> getEntityClass(String role) {
        return switch (role.toLowerCase()) {
            case "administrator" -> Administrator.class;
            case "responsible" -> Responsible.class;
            case "collaborator" -> Collaborator.class;
            default -> User.class;
        };
    }

    // ==================== SYSTEM STATS (OPTIMIZED - SINGLE QUERY) ====================

    /**
     * Get all system statistics in a single optimized query.
     * Replaces 6 separate queries with 1 aggregation query.
     */
    public Map<String, Object> getSystemStats() {
        // Single query for all counts using CASE expressions
        Object[] result = entityManager.createQuery(
            "SELECT " +
            "  COUNT(u), " +
            "  SUM(CASE WHEN u.active = true THEN 1 ELSE 0 END), " +
            "  SUM(CASE WHEN u.active = false OR u.active IS NULL THEN 1 ELSE 0 END), " +
            "  SUM(CASE WHEN TYPE(u) = Collaborator THEN 1 ELSE 0 END), " +
            "  SUM(CASE WHEN TYPE(u) = Responsible THEN 1 ELSE 0 END), " +
            "  SUM(CASE WHEN TYPE(u) = Administrator THEN 1 ELSE 0 END) " +
            "FROM User u", Object[].class)
            .getSingleResult();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", ((Number) result[0]).longValue());
        stats.put("activeUsers", result[1] != null ? ((Number) result[1]).longValue() : 0L);
        stats.put("inactiveUsers", result[2] != null ? ((Number) result[2]).longValue() : 0L);
        
        Map<String, Long> usersByRole = new HashMap<>();
        usersByRole.put("Collaborator", result[3] != null ? ((Number) result[3]).longValue() : 0L);
        usersByRole.put("Responsible", result[4] != null ? ((Number) result[4]).longValue() : 0L);
        usersByRole.put("Administrator", result[5] != null ? ((Number) result[5]).longValue() : 0L);
        stats.put("usersByRole", usersByRole);
        
        // Add tags and publications count
        Long totalTags = entityManager.createQuery(
                "SELECT COUNT(t) FROM Tag t", Long.class)
                .getSingleResult();
        stats.put("totalTags", totalTags);
        
        Long totalPublications = entityManager.createQuery(
                "SELECT COUNT(p) FROM Publication p", Long.class)
                .getSingleResult();
        stats.put("totalPublications", totalPublications);
        
        return stats;
    }

    // ==================== USER MANAGEMENT ====================

    /**
     * Create a user and defines role.
     */
    public User createUserWithRole(String username, String name, String email, String role, String adminUsername, String ipAddress)
            throws MyEntityExistsException { // Add exception to signature

        if (find(username) != null) {
            throw new MyEntityExistsException("User '" + username + "' already exists.");
        }
        String password = UUID.randomUUID().toString().substring(0, 8);
        User user = switch (role.toLowerCase()) {
            case "administrator" -> new Administrator(username, Hasher.hash(password), name, email);
            case "responsible" -> new Responsible(username, Hasher.hash(password), name, email);
            case "collaborator" -> new Collaborator(username, Hasher.hash(password), name, email);
            case "user" -> new User(username, Hasher.hash(password), name, email); // Explicit case for generic User
            default -> throw new IllegalArgumentException("Invalid role provided: " + role); // Fail fast
        };
        auditLogBean.logAction(adminUsername, "USER_CREATED", username,
                "User account created with role: " + role, ipAddress);
        entityManager.persist(user);
        try {
            emailBean.send(email, "Account Created","Your account has been created.\nUsername: " + username + "\nPassword: " + password);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }

        return user;
    }

    /**
     * Activate a user account.
     */
    public void activateUser(String username, String adminUsername) throws MyEntityNotFoundException {
        activateUser(username, adminUsername, null);
    }

    /**
     * Activate a user account with IP logging.
     */
    public void activateUser(String username, String adminUsername, String ipAddress) 
            throws MyEntityNotFoundException {
        User user = findOrFail(username);
        user.setActive(true);
        auditLogBean.logAction(adminUsername, "USER_ACTIVATED", username, 
            "User account activated", ipAddress);
    }

    /**
     * Update user details (name, email)
     */
    public void updateUserDetails(String username, String name, String email, String adminUsername, String ipAddress)
            throws MyEntityNotFoundException {

        int updatedCount = entityManager.createQuery(
                        "UPDATE User u SET u.name = :name, u.email = :email WHERE u.username = :username")
                .setParameter("name", name)
                .setParameter("email", email)
                .setParameter("username", username)
                .executeUpdate();
        if (updatedCount == 0) {
            throw new MyEntityNotFoundException("User " + username + " not found");
        }
        auditLogBean.logAction(adminUsername, "USER_UPDATED", username,
                "Updated name and email", ipAddress);
    }

    /**
     * Change user role by updating the discriminator column (DTYPE).
     * This uses a native query since JPQL does not support changing entity type.
     */
    public void changeUserRole(String username, String newRole, String adminUsername, String ipAddress) 
            throws MyEntityNotFoundException {
        
        User user = findOrFail(username);
        String oldRole = getUserRole(user);
        
        // Normalize role name (capitalize first letter)
        // Ensure standard casing: "Administrator", "Responsible", "Collaborator", "User"
        String normalizedRole = switch (newRole.toLowerCase()) {
            case "administrator" -> "Administrator";
            case "responsible" -> "Responsible";
            case "collaborator" -> "Collaborator";
            case "user" -> "User";
            default -> throw new IllegalArgumentException("Invalid role: " + newRole);
        };
        
        if (oldRole.equalsIgnoreCase(normalizedRole)) {
            return; // No change needed
        }

        // Safety check: Prevent demoting the last active administrator
        if (oldRole.equals("Administrator") && !normalizedRole.equals("Administrator") && isLastActiveAdmin()) {
            throw new IllegalArgumentException("Cannot change the role of the last active administrator");
        }

        // Execute native query to update DTYPE
        // NOTE: Table name is 'users' as defined in User entity
        entityManager.createNativeQuery("UPDATE users SET DTYPE = :role WHERE username = :username")
                .setParameter("role", normalizedRole)
                .setParameter("username", username)
                .executeUpdate();
        
        // If demoting from Collaborator (or subclass) to plain User, we should clean up relationships
        // since plain Users don't have publications or subscriptions.
        // The DTYPE change itself doesn't delete the rows in join tables, potentially leaving orphans.
        boolean wasCollaborator = user instanceof Collaborator;
        boolean becomingPlainUser = normalizedRole.equals("User");
        
        if (wasCollaborator && becomingPlainUser) {
            Collaborator collaborator = (Collaborator) user;
            
            // Clear publications (remove from authors list)
            for (Publication pub : new ArrayList<>(collaborator.getPublications())) {
                pub.getAuthors().remove(collaborator);
            }
            collaborator.getPublications().clear();
            
            // Clear subscriptions
            for (Tag tag : new HashSet<>(collaborator.getSubscriptions())) {
                collaborator.removeSubscription(tag);
            }
            
            // We don't delete comments/ratings, they just stay associated with the user
            // even though the User class doesn't expose the collection accessor.
        }

        // Force a flush to DB and clear context so next fetch gets the new Class type
        entityManager.flush();
        entityManager.clear();

        auditLogBean.logAction(adminUsername, "USER_ROLE_CHANGED", username, 
                "Role changed from " + oldRole + " to " + normalizedRole, ipAddress);
    }


    /**
     * Deactivate a user account.
     */
    public void deactivateUser(String username, String adminUsername) throws MyEntityNotFoundException {
        deactivateUser(username, adminUsername, null);
    }

    /**
     * Deactivate a user account with IP logging.
     */
    public void deactivateUser(String username, String adminUsername, String ipAddress) 
            throws MyEntityNotFoundException {
        User user = findOrFail(username);
        
        // Prevent self-deactivation
        if (username.equals(adminUsername)) {
            throw new IllegalArgumentException("Cannot deactivate your own account");
        }
        
        // Prevent deactivating last admin
        if (user instanceof Administrator && isLastActiveAdmin()) {
            throw new IllegalArgumentException("Cannot deactivate the last active administrator");
        }
        
        user.setActive(false);
        auditLogBean.logAction(adminUsername, "USER_DEACTIVATED", username, 
            "User account deactivated", ipAddress);
    }

    /**
     * Delete a user permanently.
     * Orphans user content (publications remain, comments/ratings have author set to NULL).
     */
    public void deleteUser(String username, String adminUsername) throws MyEntityNotFoundException {
        deleteUser(username, adminUsername, null);
    }

    /**
     * Delete a user permanently with IP logging.
     * Orphans user content (publications remain, comments/ratings have author set to NULL).
     */
    public void deleteUser(String username, String adminUsername, String ipAddress) 
            throws MyEntityNotFoundException {
        User user = findOrFail(username);
        
        // Prevent self-deletion
        if (username.equals(adminUsername)) {
            throw new IllegalArgumentException("Cannot delete your own account");
        }
        
        // Prevent deleting last admin
        if (user instanceof Administrator && isLastActiveAdmin()) {
            throw new IllegalArgumentException("Cannot delete the last active administrator");
        }
        
        String role = user.getClass().getSimpleName();
        
        // Handle Collaborator relationships (includes Responsible and Administrator)
        if (user instanceof Collaborator collaborator) {
            // Remove from publications (ManyToMany - user is not the owning side)
            // Publications remain but user is removed from authors list
            for (Publication pub : new ArrayList<>(collaborator.getPublications())) {
                pub.getAuthors().remove(collaborator);
            }
            collaborator.getPublications().clear();
            
            // Orphan comments - set author to NULL instead of deleting
            // This preserves comment history while removing author reference
            entityManager.createQuery(
                "UPDATE Comment c SET c.author = NULL WHERE c.author = :author")
                .setParameter("author", collaborator)
                .executeUpdate();
            
            // Orphan ratings - set user to NULL instead of deleting  
            entityManager.createQuery(
                "UPDATE Rating r SET r.user = NULL WHERE r.user = :user")
                .setParameter("user", collaborator)
                .executeUpdate();
            
            // Remove subscriptions (ManyToMany)
            for (Tag tag : new HashSet<>(collaborator.getSubscriptions())) {
                collaborator.removeSubscription(tag);
            }
        }
        
        // Log before deletion
        auditLogBean.logAction(adminUsername, "USER_DELETED", username, 
            "User deleted. Role was: " + role, ipAddress);
        
        entityManager.remove(user);
    }

    /**
     * Check if there's only one active administrator in the system.
     */
    private boolean isLastActiveAdmin() {
        Long count = entityManager.createQuery(
            "SELECT COUNT(a) FROM Administrator a WHERE a.active = true", Long.class)
            .getSingleResult();
        return count <= 1;
    }

    /**
     * Get the role/type of a user.
     */
    public String getUserRole(User user) {
        if (user instanceof Administrator) return "Administrator";
        if (user instanceof Responsible) return "Responsible";
        if (user instanceof Collaborator) return "Collaborator";
        return "User";
    }

    /**
     * Count users by active status.
     */
    public long countActiveUsers() {
        return entityManager.createQuery(
            "SELECT COUNT(u) FROM User u WHERE u.active = true", Long.class)
            .getSingleResult();
    }

    public long countInactiveUsers() {
        return entityManager.createQuery(
            "SELECT COUNT(u) FROM User u WHERE u.active = false OR u.active IS NULL", Long.class)
            .getSingleResult();
    }

    // ==================== PASSWORD MANAGEMENT ====================

    /**
     * Change password for authenticated user.
     * Verifies current password before allowing change.
     * 
     * @param username The username of the authenticated user
     * @param currentPassword The user's current password (plaintext)
     * @param newPassword The desired new password (plaintext)
     * @throws MyEntityNotFoundException if user not found
     * @throws IllegalArgumentException if current password is wrong or new password is same as current
     */
    public void changePassword(String username, String currentPassword, String newPassword) 
            throws MyEntityNotFoundException, IllegalArgumentException {
        User user = findOrFail(username);
        
        // Verify current password using constant-time comparison
        if (!Hasher.verify(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        
        // Prevent setting the same password (security best practice)
        if (Hasher.verify(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("New password must be different from current password");
        }
        
        // Update password with new hash
        user.setPassword(Hasher.hash(newPassword));
        
        // Log the password change action
        auditLogBean.logAction(username, "PASSWORD_CHANGED", username, 
            "User changed their password", null);
    }

    public void sendPasswordResetEmail(String email) throws MyEntityNotFoundException {
        List<User> users = entityManager.createQuery(
                "SELECT u FROM User u WHERE u.email = :email", User.class)
                .setParameter("email", email)
                .getResultList();

        if (users.isEmpty()) {
            // We do not want to reveal if an email exists or not for security reasons,
            // but internally we just return.
            // However, the interface contract might require an exception or boolean.
            // For now, let's throw exception so the caller knows, but the WS layer should mask it.
            throw new MyEntityNotFoundException("User with email " + email + " not found");
        }

        User user = users.get(0);
        String token = UUID.randomUUID().toString();
        
        // Store the HASHED token in DB for security (never store raw tokens)
        // Use unsalted hash for searchability
        user.setResetToken(Hasher.hashWithoutSalt(token));
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(1)); // Valid for 1 hour

        try {
            // Build the reset URL with the token
            String resetUrl = "http://localhost:3000/auth/reset-password?token=" + token;
            
            // Send the reset URL to the user via email
            emailBean.send(user.getEmail(), "Password Reset Request", 
                "You have requested to reset your password.\n\n" +
                "Click the link below to reset your password:\n" +
                resetUrl + "\n\n" +
                "This link will expire in 1 hour.\n\n" +
                "If you did not request this reset, please ignore this email.");
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    public void resetPassword(String token, String newPassword) throws IllegalArgumentException {
        // Hash the input token to compare with stored hash
        String hashedToken = Hasher.hashWithoutSalt(token);
        
        List<User> users = entityManager.createQuery(
                "SELECT u FROM User u WHERE u.resetToken = :token", User.class)
                .setParameter("token", hashedToken)
                .getResultList();

        if (users.isEmpty()) {
            throw new IllegalArgumentException("Invalid token");
        }

        User user = users.get(0);

        if (user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Token expired");
        }

        user.setPassword(Hasher.hash(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
    }
}
