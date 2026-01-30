package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.mail.MessagingException;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Collaborator;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Tag;

import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class TagNotificationBean {
    
    private static final String FRONTEND_BASE_URL = "http://localhost:3000";
    private static final Logger logger = Logger.getLogger(TagNotificationBean.class.getName());
    
    @EJB
    private EmailBean emailBean;
    
    /**
     * Notifies subscribers when a tag is deleted.
     * @param tag The tag being deleted
     * @param actorUsername Username of the person who deleted the tag (excluded from notifications)
     */
    public void notifyTagDeleted(Tag tag, String actorUsername) {
        if (tag == null || tag.getSubscribers() == null || tag.getSubscribers().isEmpty()) {
            return;
        }
        
        String subject = "Tag Deleted: " + tag.getName();
        String body = String.format(
            "Hello,\n\n" +
            "The tag '%s' you were subscribed to has been deleted.\n\n" +
            "You have been automatically unsubscribed from this tag.\n\n" +
            "Best regards,\n" +
            "Academic Publications System",
            tag.getName()
        );
        
        sendNotifications(tag.getSubscribers(), subject, body, actorUsername);
    }
    
    /**
     * Notifies subscribers when a new publication is added with a tag.
     * @param tag The tag that was added to a new publication
     * @param publicationTitle Title of the new publication
     * @param publicationId ID of the new publication
     * @param actorUsername Username of the person who created the publication (excluded from notifications)
     */
    public void notifyNewPublicationWithTag(Tag tag, String publicationTitle, Long publicationId, String actorUsername) {
        if (tag == null || tag.getSubscribers() == null || tag.getSubscribers().isEmpty()) {
            return;
        }
        String safeTitle = normalizeTitle(publicationTitle);
        
        String subject = "New Publication with Tag: " + tag.getName();
        String publicationLink = buildPublicationLink(publicationId);
        String body = String.format(
            "Hello,\n\n" +
            "A new publication has been added with the tag '%s' that you are subscribed to.\n\n" +
            "Publication: %s (ID: %d)\n\n" +
            "Publication link: %s\n\n" +
            "Check it out in the Academic Publications System.\n\n" +
            "Best regards,\n" +
            "Academic Publications System",
            tag.getName(),
            safeTitle,
            publicationId,
            publicationLink
        );
        
        sendNotifications(tag.getSubscribers(), subject, body, actorUsername);
    }
    
    /**
     * Notifies subscribers when a tag is added to an existing publication.
     * @param tag The tag that was added
     * @param publicationTitle Title of the publication
     * @param publicationId ID of the publication
     * @param actorUsername Username of the person who added the tag (excluded from notifications)
     */
    public void notifyTagAddedToPublication(Tag tag, String publicationTitle, Long publicationId, String actorUsername) {
        if (tag == null || tag.getSubscribers() == null || tag.getSubscribers().isEmpty()) {
            return;
        }
        String safeTitle = normalizeTitle(publicationTitle);
        
        String subject = "Tag Added to Publication: " + tag.getName();
        String publicationLink = buildPublicationLink(publicationId);
        String body = String.format(
            "Hello,\n\n" +
            "The tag '%s' you are subscribed to has been added to a publication.\n\n" +
            "Publication: %s (ID: %d)\n\n" +
            "Publication link: %s\n\n" +
            "Check it out in the Academic Publications System.\n\n" +
            "Best regards,\n" +
            "Academic Publications System",
            tag.getName(),
            safeTitle,
            publicationId,
            publicationLink
        );
        
        sendNotifications(tag.getSubscribers(), subject, body, actorUsername);
    }
    
    /**
     * Notifies subscribers when a tag is removed from a publication.
     * @param tag The tag that was removed
     * @param publicationTitle Title of the publication
     * @param publicationId ID of the publication
     * @param actorUsername Username of the person who removed the tag (excluded from notifications)
     */
    public void notifyTagRemovedFromPublication(Tag tag, String publicationTitle, Long publicationId, String actorUsername) {
        if (tag == null || tag.getSubscribers() == null || tag.getSubscribers().isEmpty()) {
            return;
        }
        String safeTitle = normalizeTitle(publicationTitle);
        
        String subject = "Tag Removed from Publication: " + tag.getName();
        String publicationLink = buildPublicationLink(publicationId);
        String body = String.format(
            "Hello,\n\n" +
            "The tag '%s' you are subscribed to has been removed from a publication.\n\n" +
            "Publication: %s (ID: %d)\n\n" +
            "Publication link: %s\n\n" +
            "Best regards,\n" +
            "Academic Publications System",
            tag.getName(),
            safeTitle,
            publicationId,
            publicationLink
        );
        
        sendNotifications(tag.getSubscribers(), subject, body, actorUsername);
    }
    
    /**
     * Sends email notifications to a set of subscribers, excluding the actor.
     * @param subscribers Set of collaborators to notify
     * @param subject Email subject
     * @param body Email body
     * @param actorUsername Username to exclude from notifications
     */
    private void sendNotifications(Set<Collaborator> subscribers, String subject, String body, String actorUsername) {
        for (Collaborator subscriber : subscribers) {
            if (subscriber == null) {
                continue;
            }
            String subscriberUsername = subscriber.getUsername();
            // Skip the actor
            if (actorUsername != null && actorUsername.equals(subscriberUsername)) {
                continue;
            }
            String email = subscriber.getEmail();
            if (email == null || email.isBlank()) {
                continue;
            }
            
            try {
                emailBean.send(email, subject, body);
                logger.log(Level.INFO, "Tag notification sent to {0}", email);
            } catch (MessagingException e) {
                // Log error but don't fail the transaction
                logger.log(Level.WARNING, 
                    "Failed to send tag notification email to {0}: {1}", 
                    new Object[]{email, e.getMessage()});
            }
        }
    }

    private String normalizeTitle(String title) {
        if (title == null || title.isBlank()) {
            return "Untitled";
        }
        return title;
    }

    private String buildPublicationLink(Long publicationId) {
        if (publicationId == null) {
            return FRONTEND_BASE_URL + "/publications";
        }
        return FRONTEND_BASE_URL + "/publications/" + publicationId;
    }
}
