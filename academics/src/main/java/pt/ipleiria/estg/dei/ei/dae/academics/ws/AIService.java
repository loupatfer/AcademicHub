package pt.ipleiria.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.FullPublicationDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.PublicationBean;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.SummaryAIBean;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Publication;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.academics.security.Authenticated;

import java.util.HashMap;
import java.util.Map;

@Path("publications")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class AIService {

    @EJB
    private SummaryAIBean summaryAIBean;

    @EJB
    private PublicationBean publicationBean;

    @Context
    private SecurityContext securityContext;

    /**
     * EP38 - Consultar Estado da Geração de Resumo
     * GET /api/publications/{pubId}/ai/summary
     */
    @GET
    @Path("{pubId}/ai/summary")
    @RolesAllowed({"Responsible", "Collaborator", "Administrator"})
    public Response getSummaryStatus(@PathParam("pubId") Long pubId) {
        try {
            Publication publication = publicationBean.find(pubId);
            String username = securityContext.getUserPrincipal().getName();

            // Verificar permissões (owner ou cargo superior)
            if (!isOwnerOrSuperior(publication, username)) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity(Map.of("error", "You don't have permission to view this summary"))
                        .build();
            }

            Map<String, Object> response = new HashMap<>();
            String summary = publication.getSummaryAI();

            if (summary == null || summary.isEmpty()) {
                response.put("status", "PENDING");
                response.put("summary", null);
            } else {
                response.put("status", "COMPLETED");
                response.put("summary", summary);
            }

            return Response.ok(response).build();

        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    /**
     * EP39 - Reiniciar Geração de Resumo Automático
     * POST /api/publications/{pubId}/ai/generate-summary
     */
    @POST
    @Path("{pubId}/ai/generate-summary")
    @RolesAllowed({"Responsible", "Collaborator", "Administrator"})
    public Response generateSummary(@PathParam("pubId") Long pubId) {
        try {
            Publication publication = publicationBean.find(pubId);
            String username = securityContext.getUserPrincipal().getName();

            // Verificar permissões (owner ou cargo superior)
            if (!isOwnerOrSuperior(publication, username)) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity(Map.of("error", "You don't have permission to generate summary for this publication"))
                        .build();
            }

            // Iniciar geração assíncrona
            summaryAIBean.generateSummaryAsync(pubId, username);

            return Response.status(Response.Status.ACCEPTED)
                    .entity(Map.of("status", "GENERATION_STARTED"))
                    .build();

        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    /**
     * EP40 - Corrigir/Editar Resumo (Gerado pelo IA)
     * PATCH /api/publications/{pubId}/summary
     */
    @PATCH
    @Path("{pubId}/summary")
    @RolesAllowed({"Responsible", "Collaborator", "Administrator"})
    public Response updateSummary(@PathParam("pubId") Long pubId, Map<String, String> body) {
        try {
            Publication publication = publicationBean.find(pubId);
            String username = securityContext.getUserPrincipal().getName();

            // Verificar permissões (owner ou cargo superior)
            if (!isOwnerOrSuperior(publication, username)) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity(Map.of("error", "You don't have permission to edit this summary"))
                        .build();
            }

            String newSummary = body.get("summary");
            if (newSummary == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Summary field is required"))
                        .build();
            }

            // Atualizar o resumo
            Publication updatedPublication = summaryAIBean.updateSummary(pubId, newSummary, username);

            // Retornar a publicação atualizada
            boolean isCollaborator = securityContext.isUserInRole("Collaborator");
            return Response.ok(FullPublicationDTO.from(updatedPublication, isCollaborator)).build();

        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("{pubId}/summary")
    @RolesAllowed({"Responsible", "Collaborator", "Administrator"})
    public Response getSummary(@PathParam("pubId") Long pubId) {
        try {
            Publication publication = publicationBean.find(pubId);
            String username = securityContext.getUserPrincipal().getName();

            // Verificar permissões
            if (!isOwnerOrSuperior(publication, username)) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity(Map.of("error", "You don't have permission to view this summary"))
                        .build();
            }

            String summary = publication.getSummaryAI();

            Map<String, Object> response = new HashMap<>();
            response.put("publicationId", pubId);
            response.put("summary", summary);

            return Response.ok(response).build();

        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    /**
     * Verifica se o utilizador é owner da publicação ou tem cargo superior (Responsible/Administrator)
     */
    private boolean isOwnerOrSuperior(Publication publication, String username) {
        // Administradores e Responsáveis têm sempre acesso
        if (securityContext.isUserInRole("Administrator") || securityContext.isUserInRole("Responsible")) {
            return true;
        }

        // Verificar se é autor/owner da publicação
        return publication.getAuthors().stream()
                .anyMatch(author -> author.getUsername().equals(username));
    }
}