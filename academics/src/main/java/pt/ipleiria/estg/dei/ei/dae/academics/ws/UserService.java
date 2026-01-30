package pt.ipleiria.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.mail.MessagingException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.EmailDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.AuthorDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.CollaboratorDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.PublicationDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.UserActivityDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.EmailBean;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.CollaboratorBean;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.UserActivityBean;
import jakarta.ejb.EJB;
import jakarta.ws.rs.core.MediaType;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Collaborator;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.academics.security.Authenticated;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("users") // relative url web path for this service
@Produces({MediaType.APPLICATION_JSON}) // injects header “Content-Type: application/json”
@Consumes({MediaType.APPLICATION_JSON})
@Authenticated// injects header “Accept: application/json”
@RolesAllowed({"Collaborator","Responsible", "Administrator"})
public class UserService {
    @EJB
    private CollaboratorBean collaboratorBean;
    @EJB
    private EmailBean emailBean;
    @EJB
    private UserActivityBean userActivityBean;
    @Context
    private SecurityContext securityContext;


    /**
     * Gets list of all collaborators and superior
     * @return List of all collaborators and superiors
     * @throws MyEntityNotFoundException
     * @throws MyEntityExistsException
     * @throws Throwable
     * @throws IllegalArgumentException
     */
    @GET // means: to call this endpoint, we need to use the HTTP GET method
    @Path("/") // means: the relative url path is “/api/students/”
    public List<CollaboratorDTO> getAllCollaborator() throws MyEntityNotFoundException, MyEntityExistsException, Throwable, IllegalArgumentException{
        return CollaboratorDTO.from(collaboratorBean.findAll());
    }

    /**
     * Create a new Collaborator
     * @param collaboratorDTO The data transfer object containing collaborator information to create
     * @return Response indicating the creation status
     * @throws MyEntityNotFoundException
     * @throws MyEntityExistsException
     * @throws Throwable
     * @throws IllegalArgumentException
     */
    @POST
    @Path("/")
    public Response createNewCollaborator (CollaboratorDTO collaboratorDTO) throws MyEntityNotFoundException, MyEntityExistsException, Throwable, IllegalArgumentException {

        collaboratorBean.create(
                collaboratorDTO.getUsername(),
                collaboratorDTO.getPassword(),
                collaboratorDTO.getName(),
                collaboratorDTO.getEmail()
        );

        return Response.status(Response.Status.CREATED)
                .entity(collaboratorDTO)
                .build();
    }

    /**
     * Gets users, being as of now only available the user that is login
     * @param username The username of the user to retrieve
     * @return Response containing the user data
     * @throws MyEntityNotFoundException
     * @throws MyEntityExistsException
     * @throws Throwable
     * @throws IllegalArgumentException
     */
    @GET
    @Path("{username}")
    @RolesAllowed({"Responsible", "Administrator", "Collaborator"})
    public Response getUser(@PathParam("username") String username) throws MyEntityNotFoundException, MyEntityExistsException, Throwable, IllegalArgumentException {
        var principal = securityContext.getUserPrincipal();
        if(!principal.getName().equals(username)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        var collaborator = collaboratorBean.findWithPublications(username);
        var collaboratorDTO = CollaboratorDTO.from(collaborator);
        //collaboratorDTO.setPublications(PublicationDTO.from(collaborator.getPublications(),false));
        return Response.ok(collaboratorDTO).build();
    }

    /**
     * Gets publications of a specific user
     * @param username The username of the user whose publications to retrieve
     * @return Response containing the list of publications
     * @throws MyEntityNotFoundException
     * @throws MyEntityExistsException
     * @throws Throwable
     * @throws IllegalArgumentException
     */
    @GET
    @Path("{username}/publication")
    public Response getCollaboratorPublication(@PathParam("username") String username) throws MyEntityNotFoundException, MyEntityExistsException, Throwable, IllegalArgumentException {
        var principal = securityContext.getUserPrincipal();
        if(!principal.getName().equals(username)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        var collaborator = collaboratorBean.findWithPublications(username);
        return Response.ok(PublicationDTO.from(collaborator.getPublications(),false)).build();
    }


    /**
     * Edit the user
     * @param username The username of the user to edit
     * @param collaboratorDTO The DTO containing updated user data
     * @return Response indicating the update status
     * @throws Throwable
     */
    @PUT
    @Path("{username}/edit")
    public Response updateCollaborator(@PathParam("username") String username, CollaboratorDTO collaboratorDTO) throws Throwable{
        var principal = securityContext.getUserPrincipal();
        if (!principal.getName().equals(username)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("You can only view your own activity history")
                    .build();
        }
        collaboratorDTO.setUsername(username);
        collaboratorBean.update(username,
                collaboratorDTO.getName(),
                collaboratorDTO.getEmail());
        return Response.status(Response.Status.OK)
                .entity(collaboratorDTO)
                .build();
    }

    /**
     * Send a email to the user
     * @param username The username of the recipient user
     * @param email The email content to send
     * @return Response indicating the email send status
     * @throws MyEntityNotFoundException
     * @throws MessagingException
     */
    @POST
    @Path("/{username}/email")
    public Response sendEmail(@PathParam("username") String username, EmailDTO email)
            throws MyEntityNotFoundException, MessagingException {
        Collaborator collaborator = collaboratorBean.find(username);
        emailBean.send(collaborator.getEmail(), email.getSubject(), email.getBody());
        return Response.status(Response.Status.OK).entity("E-mail sent").build();
    }

    /**
     * Gets the activity history for a user (uploads, comments, ratings, actions).
     * Users can only access their own activity history.
     *
     * @param username The username of the user whose activity to retrieve
     * @param type Optional filter by activity type: UPLOAD, COMMENT, RATING, ACTION (null for all)
     * @param page Page number (0-based, default 0)
     * @param size Page size (default 20)
     * @return Response containing paginated activity history
     * @throws MyEntityNotFoundException if user not found
     */
    @GET
    @Path("{username}/activity")
    @RolesAllowed({"Responsible", "Administrator", "Collaborator"})
    public Response getUserActivity(
            @PathParam("username") String username,
            @QueryParam("type") String type,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size)
            throws MyEntityNotFoundException {

        // Security check: users can only view their own activity
        var principal = securityContext.getUserPrincipal();
        if (!principal.getName().equals(username)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("You can only view your own activity history")
                    .build();
        }

        // Validate pagination parameters
        if (page < 0) page = 0;
        if (size < 1) size = 1;
        if (size > 100) size = 100; // Max page size

        // Validate type filter if provided
        if (type != null && !type.isBlank()) {
            String upperType = type.toUpperCase();
            if (!upperType.equals("UPLOAD") && !upperType.equals("COMMENT")
                    && !upperType.equals("RATING") && !upperType.equals("ACTION")) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Invalid type filter. Valid values: UPLOAD, COMMENT, RATING, ACTION")
                        .build();
            }
        }

        // Get activities
        List<UserActivityDTO> activities = userActivityBean.getUserActivities(username, type, page, size);
        long total = userActivityBean.countUserActivities(username, type);

        // Build paginated response
        Map<String, Object> response = new HashMap<>();
        response.put("data", activities);
        response.put("page", page);
        response.put("size", size);
        response.put("total", total);
        response.put("totalPages", (int) Math.ceil((double) total / size));

        return Response.ok(response).build();
    }

    /**
     * Gets activity statistics for a user (count per activity type).
     * Users can only access their own activity stats.
     *
     * @param username The username of the user
     * @return Response containing activity counts by type
     * @throws MyEntityNotFoundException if user not found
     */
    @GET
    @Path("{username}/activity/stats")
    @RolesAllowed({"Responsible", "Administrator", "Collaborator"})
    public Response getUserActivityStats(@PathParam("username") String username)
            throws MyEntityNotFoundException {

        // Security check: users can only view their own stats
        var principal = securityContext.getUserPrincipal();
        if (!principal.getName().equals(username)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("You can only view your own activity statistics")
                    .build();
        }

        Map<String, Long> stats = userActivityBean.getActivityStats(username);
        return Response.ok(stats).build();
    }

    /**
     * Search for users by username or name.
     * Used for finding collaborators to add as co-authors.
     * @param query Search string to match against username or name
     * @param limit Maximum number of results (default 10, max 50)
     * @return List of matching users as AuthorDTO
     */
    @GET
    @Path("/search")
    @RolesAllowed({"Responsible", "Administrator", "Collaborator"})
    public Response searchUsers(
            @QueryParam("q") String query,
            @QueryParam("limit") @DefaultValue("10") int limit) {

        if (query == null || query.trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Search query is required")
                    .build();
        }

        // Limit the maximum results
        if (limit < 1) limit = 1;
        if (limit > 50) limit = 50;

        var users = collaboratorBean.searchUsers(query, limit);
        return Response.ok(AuthorDTO.from(users)).build();
    }
}