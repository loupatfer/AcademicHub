package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

import pt.ipleiria.estg.dei.ei.dae.academics.entities.Collaborator;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

public class CollaboratorDTO implements Serializable {

    private String username;
    private String password;
    private String name;
    private String email;
    private List<PublicationDTO> publications;
    private List<TagDTO> subscriptions;
    // Default constructor (required by JPA)

    public CollaboratorDTO() {
        this.publications = new LinkedList<>();
        this.subscriptions = new LinkedList<>();
    }

    public CollaboratorDTO(String username, String password, String name, String email) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.publications = new LinkedList<>();
        this.subscriptions = new LinkedList<>();
    }

    public List<PublicationDTO> getPublications() {
        return publications;
    }

    public void setPublications(List<PublicationDTO> publications) {
        this.publications = publications;
    }
    // Getters and Setters

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * The list of tags this collaborator is subscribed to.
     */
    public List<TagDTO> getSubscriptions() {
        return subscriptions;
    }

    /**
     * Sets the list of tags this collaborator is subscribed to.
     * @param subscriptions The list of TagDTOs representing the subscriptions.
     */
    public void setSubscriptions(List<TagDTO> subscriptions) {
        this.subscriptions = subscriptions;
    }

    /**
     * Creates a CollaboratorDTO from a Collaborator entity.
     * Includes associated publications and subscriptions by default.
     * */
    public static CollaboratorDTO from(Collaborator collaborator) {
        return from(collaborator, true);
    }

    /**
     * Creates a CollaboratorDTO from a Collaborator entity.
     * Optionally includes associated publications and subscriptions.
     * SECURITY: The password is not included in the DTO for security reasons.
     * @param collaborator The Collaborator entity.
     * @param includeAssociations Whether to include associated publications and subscriptions.
     * @return A CollaboratorDTO representing the Collaborator entity.
     * */
    public static CollaboratorDTO from(Collaborator collaborator, boolean includeAssociations) {
        var dto = new CollaboratorDTO(
                collaborator.getUsername(),
                null, // Security: Never return the password
                collaborator.getName(),
                collaborator.getEmail()
        );
        if (includeAssociations) {
            // Map heavy collections only when requested
            dto.setSubscriptions(TagDTO.from(collaborator.getSubscriptions()));
            dto.setPublications(PublicationDTO.from(collaborator.getPublications(), false));
        }
        return dto;
    }

    // converts an entire list of entities into a list of DTOs
    public static List<CollaboratorDTO> from(List<Collaborator> collaborators) {
        return collaborators.stream()
                .map(c -> CollaboratorDTO.from(c, false)) // Lists should ALWAYS be shallow for performance
                .collect(Collectors.toList());
    }
}
