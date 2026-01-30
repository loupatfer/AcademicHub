package pt.ipleiria.estg.dei.ei.dae.academics.ws;

import jakarta.ejb.EJB;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.AuthDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.ChangePasswordDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.ForgotPasswordDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.NewPasswordDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.UserDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.UserBean;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.academics.security.Authenticated;
import pt.ipleiria.estg.dei.ei.dae.academics.security.TokenIssuer;

@Path("auth")
@Produces({MediaType.APPLICATION_JSON})
@Consumes({MediaType.APPLICATION_JSON})
public class AuthService {
    @EJB
    private UserBean userBean;
    @Context
    private SecurityContext securityContext;


    @POST
    @Path("/login")
    public Response authenticate(@Valid AuthDTO auth) {
        if (userBean.canLogin(auth.getUsername(), auth.getPassword())) {
            String token = TokenIssuer.issue(auth.getUsername());
            return Response.ok(token).build();
        }
        return Response.status(Response.Status.UNAUTHORIZED).build();
    }

    @GET
    @Authenticated
    @Path("/user")
    public Response getAuthenticatedUser() {
        var username = securityContext.getUserPrincipal().getName();
        var user = userBean.find(username);
        return Response.ok(UserDTO.from(user)).build();
    }

    @PUT
    @Authenticated
    @Path("/change-password")
    public Response changePassword(@Valid ChangePasswordDTO changePasswordDTO) {
        var username = securityContext.getUserPrincipal().getName();
        try {
            userBean.changePassword(username, changePasswordDTO.getCurrentPassword(), 
                changePasswordDTO.getNewPassword());
            return Response.ok().entity("Password changed successfully").build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @POST
    @Path("/forgot-password")
    public Response forgotPassword(@Valid ForgotPasswordDTO forgotPasswordDTO) {
        try {
            userBean.sendPasswordResetEmail(forgotPasswordDTO.getEmail());
        } catch (MyEntityNotFoundException e) {
            // Log the error but return 204 to prevent user enumeration
            // In a real app we might want to log this
        }
        // Always return 204 No Content - don't reveal if email exists
        return Response.noContent().build();
    }

    @POST
    @Path("/reset-password")
    public Response resetPassword(@Valid NewPasswordDTO newPasswordDTO) {
        try {
            userBean.resetPassword(newPasswordDTO.getToken(), newPasswordDTO.getNewPassword());
            return Response.ok("Password successfully reset.").build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }
}
