package pt.ipleiria.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.TagDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.CollaboratorBean;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.academics.security.Authenticated;


@Path("subscriptions")
@Authenticated
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"Collaborator", "Responsible", "Administrator"})
public class SubscriptionService {
    @EJB
    private CollaboratorBean collaboratorBean;
    @Context
    private SecurityContext securityContext;


    /**
     * Subscribes the authenticated user to a tag.
     * @param tagDTO The DTO with the ID of the tag to subscribe to.
     * @return Subscribes the authenticated user to a tag.
     * @throws MyEntityNotFoundException
     * @throws MyEntityExistsException
     */
    @POST
    public Response subscribe(TagDTO tagDTO) throws MyEntityNotFoundException, MyEntityExistsException {
        // SECURITY: Get the username from the token, NOT the URL
        var tagId = tagDTO.getId();
        String username = securityContext.getUserPrincipal().getName();
        collaboratorBean.subscribeToTag(username, tagId);
        return Response.status(Response.Status.CREATED).build();
    }


    /**
     * Unsubscribes the authenticated user from a tag.
     * @param tagId The ID of the tag to unsubscribe from.
     * @return A Response indicating the outcome of the operation.
     * */
    @DELETE
    @Path("{tagId}")
    public Response unsubscribe(@PathParam("tagId") long tagId) throws MyEntityNotFoundException {
        String username = securityContext.getUserPrincipal().getName();
        collaboratorBean.unsubscribeFromTag(username, tagId);
        return Response.noContent().build();
    }


    /**
     * Gets the tags the authenticated user is subscribed to.
     * @return A list of TagDTOs representing the subscribed tags.
     * */
    @GET
    public Response getSubscriptions() throws MyEntityNotFoundException {
        String username = securityContext.getUserPrincipal().getName();
        var collaborator = collaboratorBean.findWithSubscriptions(username);
        var tags = collaborator.getSubscriptions();
        return Response.ok(TagDTO.from(tags)).build();
    }
}
