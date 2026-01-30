package pt.ipleiria.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.TagDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.TagBean;
import jakarta.ejb.EJB;
import jakarta.ws.rs.core.MediaType;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.ScientificArea;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Tag;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.academics.security.Authenticated;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Path("tags") // relative url web path for this service
@Produces({MediaType.APPLICATION_JSON}) // injects header “Content-Type: application/json”
@Consumes({MediaType.APPLICATION_JSON}) // injects header “Accept: application/json”
public class TagService {
    @EJB
    private TagBean tagBean;

    @Context
    private SecurityContext securityContext;
    @GET // means: to call this endpoint, we need to use the HTTP GET method
    public Response getTags(@QueryParam("q") String q) {
        if (q == null || q.isBlank()) {
            // sem query → todas
            return Response.ok(TagDTO.from(tagBean.findAll())).build();
        } else {
            // com query → filtradas
            return Response.ok(TagDTO.from(tagBean.search(q))).build();
        }
    }

    /**
     * Returns all available scientific areas for dropdown population.
     * @return List of scientific areas with name and displayName
     */
    @GET
    @Path("/scientific-areas")
    public Response getScientificAreas() {
        List<Map<String, String>> areas = Arrays.stream(ScientificArea.values())
                .map(area -> Map.of(
                        "name", area.name(),
                        "displayName", area.getDisplayName()
                ))
                .collect(Collectors.toList());
        return Response.ok(areas).build();
    }

    @POST
    @Path("/")
    @Authenticated
    @RolesAllowed({"Administrator"})
    public Response createNewTag (TagDTO tagDTO) throws MyEntityNotFoundException, MyEntityExistsException, Throwable, IllegalArgumentException{
        // Validate name
        if (tagDTO.getName() == null || tagDTO.getName().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Tag name is required"))
                    .build();
        }

        // Validate and parse scientific area (required)
        if (tagDTO.getScientificArea() == null || tagDTO.getScientificArea().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Scientific area is required"))
                    .build();
        }

        ScientificArea scientificArea = ScientificArea.fromDisplayName(tagDTO.getScientificArea());
        
        String username = securityContext.getUserPrincipal().getName();
        Tag tag = tagBean.create(
                tagDTO.getName(),
                scientificArea,
                username
        );

        return Response.status(Response.Status.CREATED)
                .entity(TagDTO.from(tag))
                .build();
    }

    /**
     * Deletes the tag with the given ID.
     * @param id The ID of the tag to delete.
     */
    @DELETE
    @Path("/{id}")
    @Authenticated
    @RolesAllowed({"Administrator"})
    public Response deleteTag(@PathParam("id") long id) throws MyEntityNotFoundException {
        String username = securityContext.getUserPrincipal().getName();
        tagBean.delete(id, username);
        return Response.noContent().build();
    }

}
