package pt.ipleiria.estg.dei.ei.dae.academics.security;

import io.jsonwebtoken.Jwts;
import jakarta.annotation.Priority;
import jakarta.ejb.EJB;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.Provider;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.UserBean;
import javax.crypto.spec.SecretKeySpec;
import java.lang.reflect.Method;
import java.security.Principal;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthenticationFilter implements ContainerRequestFilter {
    @EJB
    private UserBean userBean;
    @Context
    private UriInfo uriInfo;
    @Context
    private ResourceInfo resourceInfo;

    @Override
    public void filter(ContainerRequestContext requestContext) {
        Method method = resourceInfo.getResourceMethod();
        Class<?> resourceClass = resourceInfo.getResourceClass();
        
        // Check if authentication is required for this endpoint
        boolean isAuthRequired = method.isAnnotationPresent(Authenticated.class) ||
                                 resourceClass.isAnnotationPresent(Authenticated.class);
        
        var header = requestContext.getHeaderString(HttpHeaders.AUTHORIZATION);
        
        // If no token provided
        if (header == null || !header.startsWith("Bearer ")) {
            if (isAuthRequired) {
                throw new NotAuthorizedException("Authorization header must be provided");
            }
            // No token and not required - proceed as anonymous
            return;
        }
        
        // Token provided - validate it and set security context
        String token = header.substring("Bearer".length()).trim();
        
        try {
            String username = getUsername(token);
            var user = userBean.find(username);
            
            if (user == null) {
                if (isAuthRequired) {
                    throw new NotAuthorizedException("User not found");
                }
                return;
            }
            
            requestContext.setSecurityContext(new SecurityContext() {
                @Override
                public Principal getUserPrincipal() {
                    return user::getUsername;
                }
                @Override
                public boolean isUserInRole(String s) {
                    return org.hibernate.Hibernate.getClass(user).getSimpleName().equals(s);
                }
                @Override
                public boolean isSecure() {
                    return uriInfo.getAbsolutePath().toString().startsWith("https");
                }
                @Override
                public String getAuthenticationScheme() { 
                    return "Bearer"; 
                }
            });
        } catch (NotAuthorizedException e) {
            if (isAuthRequired) {
                throw e;
            }
            // Invalid token but authentication not required - proceed as anonymous
        } catch (Exception e) {
            if (isAuthRequired) {
                throw new NotAuthorizedException("Invalid JWT");
            }
            // Invalid token but authentication not required - proceed as anonymous
        }
    }
    
    private String getUsername(String token) {
        var key = new SecretKeySpec(
                TokenIssuer.SECRET_KEY, TokenIssuer.ALGORITHM);
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
        } catch (Exception e) {
            throw new NotAuthorizedException("Invalid JWT");
        }
    }
}
