package pt.ipleiria.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.*;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.*;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Comment;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Publication;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Tag;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.AlreadyInDesiredStateException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.academics.security.Authenticated;


import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;


@Path("publications")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequestScoped
public class PublicationService {
    @Context
    private SecurityContext securityContext;


    private static final int DEFAULT_PAGE_SIZE_PUBLICATIONS = 20;
    private static final int MAX_PAGE_SIZE_PUBLICATIONS = 100;
    private static final int DEFAULT_PAGE_SIZE_LOGS = 50;
    private static final int MAX_PAGE_SIZE_LOGS = 200;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "zip");

    private boolean isCollaborator;
    @EJB
    private PublicationBean publicationBean;
    @EJB
    private RatingBean ratingBean;
    @EJB
    private CommentBean commentBean;
    @EJB
    private PublicationLogBean publicationLogBean;
    @POST
    @Path("upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Authenticated
    @RolesAllowed({"Responsible","Collaborator", "Administrator"})
    public Response upload(MultipartFormDataInput form)
            throws IOException, MyEntityNotFoundException {
        var username = securityContext.getUserPrincipal().getName();

        var filePart = form.getFormDataMap().get("file").get(0);
        var fileName = filePart.getFileName();
        var inputStream = filePart.getBody(InputStream.class, null);
        if (!isAllowedFile(fileName)) {
            return Response.status(Response.Status.NOT_ACCEPTABLE)
                    .entity("File uploaded isn't .pdf or .zip")
                    .build();
        }
        // Extract tag IDs from form data
        List<Long> tagIds = new ArrayList<>();
        if (form.getFormDataMap().containsKey("tags")) {
            tagIds = form.getFormDataMap().get("tags").stream()
                    .map(part -> {
                        try {
                            return Long.parseLong(part.getBodyAsString());
                        } catch (IOException | NumberFormatException e) {
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        
        // Extract confidential flag from form data
        Boolean confidential = false;
        if (form.getFormDataMap().containsKey("confidential")) {
            try {
                String confidentialStr = form.getFormDataMap().get("confidential").get(0).getBodyAsString();
                confidential = Boolean.parseBoolean(confidentialStr);
            } catch (IOException e) {
                confidential = false;
            }
        }

        // Extract title from form data
        String title = null;
        if (form.getFormDataMap().containsKey("title")) {
            try {
                title = form.getFormDataMap().get("title").get(0).getBodyAsString();
            } catch (IOException e) {
                title = null;
            }
        }

        // Use filename if title is empty
        if (title == null || title.isBlank()) {
            title = fileName;
        }

        // Extract co-author usernames from form data
        List<String> coAuthors = new ArrayList<>();
        if (form.getFormDataMap().containsKey("coAuthors")) {
            coAuthors = form.getFormDataMap().get("coAuthors").stream()
                    .map(part -> {
                        try {
                            return part.getBodyAsString().trim();
                        } catch (IOException e) {
                            return null;
                        }
                    })
                    .filter(s -> s != null && !s.isBlank())
                    .collect(Collectors.toList());
        }
        
        publicationBean.create(fileName, username, inputStream, title, tagIds, confidential, coAuthors);
        return Response.ok("File uploaded successfully: " + fileName)
                .build();
    }

    /**
     * Get the publications according to parameters
     * @param tags
     * @param author Name you wanna search
     * @param title Title of the publication you wanna search
     * @param scientificArea Scientific area to filter by (e.g., "COMPUTACAO", "FISICA")
     * @param mine Boolean to know if it the publication of user logon
     * @param sortBy Sort By
     * @param order Order if it should be asc or desc
     * @param page Page that should present in the query
     * @param size The maximium size of the query
     * @return Publication according to the query
     */
    @GET
    public Response searchPublications(@QueryParam("tag") List<String> tags,
                                        @QueryParam("author") String author,
                                        @QueryParam("title")  String title,
                                        @QueryParam("scientificArea") String scientificArea,
                                        @QueryParam("mine") @DefaultValue("false") boolean mine,
                                        @QueryParam("sort_by") @DefaultValue("filename") String sortBy,
                                        @QueryParam("order") @DefaultValue("asc") String order,
                                        @QueryParam("page") @DefaultValue("0") int page,
                                        @QueryParam("size") @DefaultValue("20") int size) {

        page = Math.max(0, page);
        size = Math.min(Math.max(1, size), MAX_PAGE_SIZE_PUBLICATIONS);

        String username = (securityContext.getUserPrincipal() != null)
                ? securityContext.getUserPrincipal().getName()
                : null;
        
        // If mine=true but user is not authenticated, return 401
        if (mine && username == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("You must be logged in to view your publications")
                    .build();
        }
        
        List<Publication> publications;
        // Determine user role for visibility logic
        boolean isStaff = securityContext.isUserInRole("Administrator") || 
                         securityContext.isUserInRole("Responsible");
        isCollaborator = securityContext.isUserInRole("Collaborator");

            publications = publicationBean.searchPublications(
                    tags,
                    author,
                    mine,
                    sortBy,
                    order,
                    username,
                    isCollaborator,
                    isStaff,
                    page,
                    size,
                    title,
                    scientificArea
            );


        long sizeOfPublicationGot =publications.size();
        /*if(sizeOfPublicationGot == 0) {
            return Response.status(Response.Status.NOT_FOUND).entity("Oops there is no publications to see here").build();
        }*/

        long totalOfPublicationsAvailable = publicationBean.totalPublicationsAvailableWithTheQuery(tags,
                author,
                mine,
                username,
                isCollaborator,
                isStaff,
                title,
                scientificArea);

        long totalPages = (long) Math.ceil((double) totalOfPublicationsAvailable / size);

        /*
        List<PublicationDTO> dto = publications.stream()
                .map(p -> PublicationDTO.from(p, isCollaborator))
                .toList();*/
        Map<String, Object> response = new HashMap<>();
        response.put("data", PublicationDTO.from(publications,isCollaborator));
        response.put("page", page);
        response.put("size", sizeOfPublicationGot);
        response.put("totalOfPublicationsAvailable", totalOfPublicationsAvailable);
        response.put("totalPages", totalPages);

        return Response.ok(response).build();


    }


    /**
     * EP17 : Get a publication metadata
     * Returns the metadata of a publication
     * @param id ID of the publication
     * @return the publication metadata
     * @throws MyEntityNotFoundException when the id doesn't match to any publication in saved
     */
    @GET
    @Path("{id}")
    public Response getPublication(@PathParam("id") Long id) throws MyEntityNotFoundException {
        var publication = publicationBean.find(id);
        String username = (securityContext.getUserPrincipal() != null)
                ? securityContext.getUserPrincipal().getName()
                : null;

        //TODO:Delete perphaps
        isCollaborator = securityContext.isUserInRole("Collaborator");

        // It returns not found, to not give a user without the needed permissions the chance to know that it even exists
        if(isNotAllowed(publication,username)) {
            return Response.status(Response.Status.NO_CONTENT).build();
        }
        return Response.ok(FullPublicationDTO.from(publication,isCollaborator)).build();
    }


    /**
     * Alter metadata of publication
     * @param id ID of the publication
     * @param dto DTO for editing publication
     * @return Details of the publication
     * @throws MyEntityNotFoundException
     */

    @PUT
    @Path("{id}")
    @Authenticated
    @RolesAllowed({"Responsible","Collaborator", "Administrator"})
    public Response putPublication(@PathParam("id") Long id, PutPublicationDTO dto) throws MyEntityNotFoundException {
        var publication = publicationBean.find(id);
        String username = securityContext.getUserPrincipal().getName();
        //TODO:Delete perphaps
        isCollaborator = securityContext.isUserInRole("Collaborator");
        // It returns not found, to not give a user without the needed permissions the chance to know that it even exists
        if(!publication.getVisible()&&isNotAllowed(publication,username)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        publication = publicationBean.update(id, dto.getTitle(), username);
        return Response.ok(FullPublicationDTO.from(publication,isCollaborator)).build();

    }

    /**
     * EP23 download a publication with the needed verifications
     * @param id ID of the publication to be downloaded
     * @return file
     * @throws MyEntityNotFoundException
     */
    @GET
    @Path("download/{id}")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response download(@PathParam("id") long id)
            throws MyEntityNotFoundException {
        var publication = publicationBean.find(id);
        String username = (securityContext.getUserPrincipal() != null)
                ? securityContext.getUserPrincipal().getName()
                : null;
        //TODO:Delete perphaps
        isCollaborator = securityContext.isUserInRole("Collaborator");
        //It return not found, to not give a user with the not needed permissions the chance to know that the even exist
        if(isNotAllowed(publication,username)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        
        // Log the download action
        String downloadUser = (username != null) ? username : "anonymous";
        publicationLogBean.logAction(downloadUser, "DOWNLOAD_PUBLICATION", id, 
                "Publication downloaded: " + publication.getFilename());
        
        var filePath = Paths.get(publication.getFilepath());
        var filename = publication.getFilename();
        return Response.ok(filePath.toFile())
                .header("Content-Disposition",
                        "attachment;filename=\"" + filename + "\"")
                .build();
    }

    /**
     * Updates the visibility of a publication
     * @param id ID of the publication
     * @param visible DTO with the boolean of if it is visible or not
     * @return PublicationDTO with updated information
     * @throws MyEntityNotFoundException
     * @throws AlreadyInDesiredStateException
     */
    @PATCH
    @Path("{id}/visibility")
    @Authenticated
    @RolesAllowed({"Responsible", "Collaborator", "Administrator"})
    public Response updateVisibility(@PathParam("id") long id,
                                     PublicationVisibilityDTO visible)
        throws MyEntityNotFoundException, AlreadyInDesiredStateException
    {


        if(visible==null){
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        String username = securityContext.getUserPrincipal().getName();
        Publication publication = publicationBean.find(id);
        //TODO:Delete perphaps
        isCollaborator = securityContext.isUserInRole("Collaborator");
        if(isNotAllowed(publication,username)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        Publication updated =
                publicationBean.setVisible(id, visible.getVisible(),username);

        return Response.ok(
                PublicationDTO.from(updated, isCollaborator)
        ).build();

    }

    /**
     * Updates the confidentiality of a publication
     * Confidential publications are only visible to authenticated users
     * @param id ID of the publication
     * @param confidentialDTO DTO with the boolean of if it is confidential or not
     * @return PublicationDTO with updated information
     * @throws MyEntityNotFoundException
     * @throws AlreadyInDesiredStateException
     */
    @PATCH
    @Path("{id}/confidential")
    @Authenticated
    @RolesAllowed({"Responsible", "Collaborator", "Administrator"})
    public Response updateConfidential(@PathParam("id") long id,
                                       PublicationConfidentialDTO confidentialDTO)
        throws MyEntityNotFoundException, AlreadyInDesiredStateException
    {
        if(confidentialDTO == null || confidentialDTO.getConfidential() == null){
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        String username = securityContext.getUserPrincipal().getName();
        Publication publication = publicationBean.find(id);
        isCollaborator = securityContext.isUserInRole("Collaborator");
        if(isNotAllowed(publication,username)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        Publication updated =
                publicationBean.setConfidential(id, confidentialDTO.getConfidential(), username);

        return Response.ok(
                PublicationDTO.from(updated, isCollaborator)
        ).build();
    }

    //I honestly don't what the hell is this
    /*
    @GET
    public Response getStudentDocs() {
        var username = securityContext.getUserPrincipal().getName();
        var documents = publicationBean.getUserDocuments(username);
        return Response.ok(PublicationDTO.from(documents)).build();
    }
    */

    //Post tags in publication
    @POST
    @Path("{id}/tags")
    @Authenticated
    @RolesAllowed({"Responsible","Collaborator", "Administrator"})
    public Response addNewTag (@PathParam("id") Long id, TagDTO tagDTO) throws MyEntityNotFoundException, MyEntityExistsException, Throwable, IllegalArgumentException{


        try {
            String username = securityContext.getUserPrincipal().getName();
            Tag tag = publicationBean.addTag(id, tagDTO.getId(),username);
            isCollaborator = securityContext.isUserInRole("Collaborator");
            var publication = publicationBean.find(id);
            return Response.status(Response.Status.OK)
                    .entity(PublicationDTO.from(publication,isCollaborator))
                    .build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        } catch (MyEntityExistsException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(e.getMessage())
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }
    @GET
    @Path("{id}/tags")
    public Response getTag (@PathParam("id") Long id) throws MyEntityNotFoundException {
        try {
            var publication = publicationBean.find(id);
            return Response.status(Response.Status.OK)
                    .entity(TagDTO.from(publication.getTags()))
                    .build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }
    @DELETE
    @Path("{id}/tags/{tagId}")
    @Authenticated
    @RolesAllowed({"Responsible","Collaborator", "Administrator"})
    public Response removeTag (@PathParam("id") Long id, @PathParam("tagId") Long tagId) throws MyEntityNotFoundException, MyEntityExistsException {

        try {
            String username = securityContext.getUserPrincipal().getName();
            publicationBean.removeTag(id, tagId,username);
            return Response.status(Response.Status.NO_CONTENT)
                    .build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }

    // ==================== COMMENTS ====================

    /**
     * This add a comment to a given publication
     * @param id id of the publication
     * @param dto text of the comment
     * @return
     */
    @POST
    @Path("{id}/comments")
    @Authenticated
    @RolesAllowed({"Responsible","Collaborator", "Administrator"})
    public Response addComment(

            @PathParam("id") Long id,
            CommentTextDTO dto) {

        try {
            String username = securityContext.getUserPrincipal().getName();

            Comment comment = commentBean.create(id, username, dto.getText());

            return Response.status(Response.Status.CREATED)
                    .entity(CommentDTO.from(comment))
                    .build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        }catch (ForbiddenException e) {
            return Response.status(Response.Status.METHOD_NOT_ALLOWED)
                    .entity(e.getMessage())
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }

    /**
     * This get a list with the comments of a certain publication
     * @param id the id of the publication
     * @return
     * @throws MyEntityNotFoundException
     */
    @GET
    @Path("{id}/comments")
    public Response getComments(
            @PathParam("id") Long id) throws MyEntityNotFoundException {
            try {
                var publication = publicationBean.find(id);
                isCollaborator = securityContext.isUserInRole("Collaborator");
                return Response.status(Response.Status.OK)
                        .entity(CommentDTO.from(publication.getComments(),!isCollaborator))
                        .build();
            } catch (MyEntityNotFoundException e) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(e.getMessage())
                        .build();
            } catch (Exception e) {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity(e.getMessage())
                        .build();
            }
    }

    /**
     * This deletes a comment in a given publication
     * @param id
     * @param commentId
     * @return
     */
    @DELETE
    @Path("{id}/comments/{commentId}")
    @Authenticated
    @RolesAllowed({"Responsible","Collaborator", "Administrator"})
    public Response deleteComment(

            @PathParam("id") Long id,
            @PathParam("commentId") Long commentId) {
        try {
            // Verify publication exists
            String username = securityContext.getUserPrincipal().getName();

            isCollaborator = securityContext.isUserInRole("Collaborator");
            Comment comment = commentBean.find(commentId);
            if(!comment.getAuthor().getUsername().equals(username) && isCollaborator) {
                return Response.status(Response.Status.FORBIDDEN).build();
            }
            Publication publication = publicationBean.find(id);
            if(comment.getPublication().getId()!=publication.getId()){
                return Response.status(Response.Status.CONFLICT).entity("The comment and publication don't match").build();
            }
            // Delete the comment
            commentBean.delete(commentId);
            publicationLogBean.logAction(username,"REMOVE_COMMENT",id,"A comment was remove with the following id:" + commentId);

            return Response.status(Response.Status.NO_CONTENT).build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }

    /**
     * Updates the disableComments in publication, which disables comments from a publication
     * @param id
     * @param disable
     * @return
     * @throws MyEntityNotFoundException
     */
    @PATCH
    @Path("{id}/disable")
    @Consumes(MediaType.APPLICATION_JSON)
    @Authenticated
    @RolesAllowed({"Responsible", "Collaborator", "Administrator"})
    public Response disableComments(@PathParam("id") Long id

            , DisableCommentsDTO disable
    ) throws MyEntityNotFoundException {

        String username = securityContext.getUserPrincipal().getName();
        Publication publication = publicationBean.find(id);



        if(isNotAllowed(publication,username)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        publicationBean.setDisable(id,disable.isDisable(),username);
        return Response.status(Response.Status.NO_CONTENT)
                .build();

    }

    /**
     * This makes a comment visible or not in a given publication
     * @param id id of publication
     * @param commentId id of the comment
     * @param visible parameter with the value of true or false for the visibility
     * @return
     */
    @PATCH
    @Path("{id}/comments/{commentId}/visibility")
    @RolesAllowed({"Responsible", "Administrator"})
    public Response visibilityComment(
            @PathParam("id") Long id,
            @PathParam("commentId") Long commentId,
            CommentVisibilityDTO visible) throws MyEntityNotFoundException {

        String username = securityContext.getUserPrincipal().getName();
        Publication publication = publicationBean.find(id);
        // Delete the comment
        Comment comment=commentBean.find(commentId);
        if(comment.getPublication().getId()!=publication.getId()){
            return Response.status(Response.Status.CONFLICT).entity("The comment and publication doesnt match").build();
        }
        commentBean.setVisible(commentId,visible.getVisible());
        publicationLogBean.logAction(username,"ALTER_COMMENT_VISIBILITY",id,"Comment " + comment.getId() + " visibility changed to " + (visible.getVisible()?"visible":"invisible"));
        return Response.status(Response.Status.NO_CONTENT).build();

    }

    // ==================== RATINGS ====================

    /**
     * Add a rating to a publication
     * @param id id of the publication
     * @param ratingDTO
     * @return
     */
    @PUT
    @Path("{id}/rating")
    @Authenticated
    @RolesAllowed({"Responsible","Collaborator", "Administrator"})
    public Response addOrUpdateRating(

            @PathParam("id") Long id,
            RatingDTO ratingDTO) {
        try {
            String username = securityContext.getUserPrincipal().getName();
            var rating = ratingBean.createOrUpdate(id, username, ratingDTO.getValue());
            isCollaborator = securityContext.isUserInRole("Collaborator");
            // Return publication with updated rating stats
            var publication = publicationBean.find(id);
            publication.addRating(rating);
            var publicationDTO = PublicationDTO.from(publication,isCollaborator);
            publicationDTO.setRatingCount(ratingBean.getRatingCount(id));
            publicationDTO.setAverageRating(ratingBean.getAverageRating(id));
            publicationLogBean.logAction(username,"ADD_RATING",id,"A rating of " + rating.getValue() + " stars was given");
            return Response.status(Response.Status.OK)
                    .entity(publicationDTO)
                    .build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }

    /**
     * Get the rating given by the logon user to a certain publication
     * @param id
     * @return
     */
    @GET
    @Path("{id}/rating")
    @Authenticated
    @RolesAllowed({"Responsible","Collaborator", "Administrator"})
    public Response getMyRating(@PathParam("id") Long id) {

        try {
            String username = securityContext.getUserPrincipal().getName();
            var rating = ratingBean.findByPublicationAndUser(id, username);
            
            if (rating == null) {
                return Response.status(Response.Status.NO_CONTENT)
                        .entity("You have not rated this publication yet")
                        .build();
            }
            
            return Response.status(Response.Status.OK)
                    .entity(RatingDTO.from(rating))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }

    /**
     * Delete rating from a publication
     * @param id id of the publication
     * @return
     */
    @DELETE
    @Path("{id}/rating")
    @Authenticated
    @RolesAllowed({"Responsible","Collaborator", "Administrator"})
    public Response deleteRating(@PathParam("id") Long id) {
        try {
            String username = securityContext.getUserPrincipal().getName();
            ratingBean.deleteByPublicationAndUser(id, username);
            isCollaborator = securityContext.isUserInRole("Collaborator");
            
            // Return publication with updated rating stats
            var publication = publicationBean.find(id);
            var publicationDTO = PublicationDTO.from(publication, isCollaborator);
            publicationDTO.setRatingCount(ratingBean.getRatingCount(id));
            publicationDTO.setAverageRating(ratingBean.getAverageRating(id));
            publicationLogBean.logAction(username, "DELETE_RATING", id, "Rating was removed");
            
            return Response.status(Response.Status.OK)
                    .entity(publicationDTO)
                    .build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }

    /**
     * Get the history of publication changes
     * @param id
     * @return
     * @throws MyEntityNotFoundException
     */
    @GET
    @Path("{id}/history")
    public Response getPublicationHistory(@PathParam("id") Long id,
                                          @QueryParam("user") String userFilter,
                                          @QueryParam("target") String targetFilter,
                                          @QueryParam("action") String actionFilter,
                                          @QueryParam("page") @DefaultValue("0") int page,
                                          @QueryParam("size") @DefaultValue("50") int size) throws MyEntityNotFoundException {
        var publication = publicationBean.find(id);
        String username = (securityContext.getUserPrincipal() != null)
                ? securityContext.getUserPrincipal().getName()
                : null;
        

        if (!publication.getVisible() && isNotAllowed(publication,username)) {
            return Response.status(Response.Status.NO_CONTENT).build();
        }

        var logs = publicationLogBean.findWithFilters(userFilter,id,actionFilter,page,size);
        long total = publicationLogBean.countWithFilters(userFilter,id,actionFilter);
        Map<String, Object> response = new HashMap<>();
        response.put("data", PublicationLogDTO.from(logs));
        response.put("page", page);
        response.put("size", size);
        response.put("total", total);
        response.put("totalPages", (int) Math.ceil((double) total / size));
        return Response.status(Response.Status.OK).entity(response).build();
    }

    // ==================== AUTHORS (COLLABORATORS) ====================

    /**
     * Get all authors of a publication
     * @param id Publication ID
     * @return List of authors
     */
    @GET
    @Path("{id}/authors")
    public Response getAuthors(@PathParam("id") Long id) {
        try {
            var publication = publicationBean.find(id);
            String username = (securityContext.getUserPrincipal() != null)
                    ? securityContext.getUserPrincipal().getName()
                    : null;

            if (isNotAllowed(publication, username)) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }

            var authors = AuthorDTO.from(publication.getAuthors());
            
            // Include information about who is the original uploader
            Map<String, Object> response = new HashMap<>();
            response.put("authors", authors);
            response.put("originalUploader", publication.getOriginalUploader());
            
            return Response.ok(response).build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        }
    }

    /**
     * Add a co-author to a publication
     * Only authors, responsibles, and administrators can add authors
     * @param id Publication ID
     * @param authorDTO DTO containing the username to add
     * @return Updated authors list
     */
    @POST
    @Path("{id}/authors")
    @Authenticated
    @RolesAllowed({"Responsible", "Collaborator", "Administrator"})
    public Response addAuthor(@PathParam("id") Long id, AuthorDTO authorDTO) {
        try {
            String username = securityContext.getUserPrincipal().getName();
            var publication = publicationBean.find(id);

            // Check if user is authorized (must be an author or staff)
            boolean isStaff = securityContext.isUserInRole("Administrator") || 
                             securityContext.isUserInRole("Responsible");
            boolean isAuthor = publication.getAuthors().stream()
                    .anyMatch(a -> a.getUsername().equals(username));

            if (!isStaff && !isAuthor) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity("Only authors or administrators can add co-authors")
                        .build();
            }

            if (authorDTO == null || authorDTO.getUsername() == null || authorDTO.getUsername().isBlank()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Username is required")
                        .build();
            }

            publicationBean.addAuthor(id, authorDTO.getUsername(), username);
            
            // Refresh publication to get updated authors
            publication = publicationBean.find(id);
            isCollaborator = securityContext.isUserInRole("Collaborator");
            
            return Response.ok(FullPublicationDTO.from(publication, isCollaborator)).build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        } catch (MyEntityExistsException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(e.getMessage())
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }

    /**
     * Remove an author from a publication
     * Cannot remove the original uploader or the last author
     * @param id Publication ID
     * @param authorUsername Username of the author to remove
     * @return Updated authors list
     */
    @DELETE
    @Path("{id}/authors/{username}")
    @Authenticated
    @RolesAllowed({"Responsible", "Collaborator", "Administrator"})
    public Response removeAuthor(@PathParam("id") Long id, @PathParam("username") String authorUsername) {
        try {
            String username = securityContext.getUserPrincipal().getName();
            var publication = publicationBean.find(id);

            // Check if user is authorized (must be an author or staff)
            boolean isStaff = securityContext.isUserInRole("Administrator") || 
                             securityContext.isUserInRole("Responsible");
            boolean isAuthor = publication.getAuthors().stream()
                    .anyMatch(a -> a.getUsername().equals(username));

            if (!isStaff && !isAuthor) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity("Only authors or administrators can remove co-authors")
                        .build();
            }

            publicationBean.removeAuthor(id, authorUsername, username);
            
            // Refresh publication to get updated authors
            publication = publicationBean.find(id);
            isCollaborator = securityContext.isUserInRole("Collaborator");
            
            return Response.ok(FullPublicationDTO.from(publication, isCollaborator)).build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        } catch (IllegalStateException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }


    private Boolean isNotAllowed(Publication publication, String username) {
        // Anonymous users cannot see invisible or confidential publications
        if (username == null) {
            if (!publication.getVisible()) {
                return true;
            }
            // Check confidential - treat null as false
            return Boolean.TRUE.equals(publication.getConfidential());
        }
        // Authenticated users can see confidential publications
        // But collaborators can only see invisible publications if they are the author
        boolean isCollab = securityContext.isUserInRole("Collaborator");
        boolean isAuthor = publication.getAuthors().stream()
                .anyMatch(a -> a.getUsername().equals(username));
        // For invisible publications, collaborators need to be authors
        if (!publication.getVisible() && isCollab && !isAuthor) {
            return true;
        }
        return false;
    }

    /**
     * The function checks the file type if it is a pdf or zip
     * @param filename
     * @return
     */
    private boolean isAllowedFile(String filename) {
        String lower = filename.toLowerCase();

        int lastDot = lower.lastIndexOf('.');
        if (lastDot == -1) {
            return false;
        }

        String extension = lower.substring(lastDot + 1);
        return ALLOWED_EXTENSIONS.contains(extension);
    }
}

