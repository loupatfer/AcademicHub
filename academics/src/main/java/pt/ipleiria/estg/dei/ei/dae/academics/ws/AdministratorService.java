package pt.ipleiria.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ipleiria.estg.dei.ei.dae.academics.ai.OllamaClient;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.AuditLogDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.UserDTO;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.AuditLogBean;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.CollaboratorBean;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.PublicationLogBean;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.StatisticsBean;
import pt.ipleiria.estg.dei.ei.dae.academics.ejbs.UserBean;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.academics.security.Authenticated;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Service for administrative operations.
 * All endpoints require Administrator role.
 */
@Path("admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@RolesAllowed({"Administrator"})
public class AdministratorService {

    private static final int DEFAULT_PAGE_SIZE_USERS = 20;
    private static final int MAX_PAGE_SIZE_USERS = 100;
    private static final int DEFAULT_PAGE_SIZE_LOGS = 50;
    private static final int MAX_PAGE_SIZE_LOGS = 200;

    @EJB
    private UserBean userBean;

    @EJB
    private CollaboratorBean collaboratorBean;

    @EJB
    private AuditLogBean auditLogBean;

    @EJB
    private PublicationLogBean publicationLogBean;

    @EJB
    private StatisticsBean statisticsBean;

    @EJB
    private OllamaClient ollamaClient;

    @Context
    private SecurityContext securityContext;

    @Context
    private HttpServletRequest httpRequest;

    // ==================== USER MANAGEMENT ====================
    /*
     *
     * EP04: Create a new user with specified role.
     */
    @POST
    @Path("users")
    public Response createUser(UserDTO userCreateDTO) {
        try {
            String adminUsername = securityContext.getUserPrincipal().getName();
            String ipAddress = getClientIpAddress();

            // Validate role before calling bean to avoid EJBException wrapping logic
            String role = userCreateDTO.getRole();
            if (role == null || role.isBlank() ||
                (!role.equalsIgnoreCase("Administrator") &&
                 !role.equalsIgnoreCase("Responsible") &&
                 !role.equalsIgnoreCase("Collaborator") &&
                 !role.equalsIgnoreCase("User"))) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Invalid role: " + role).build();
            }

            var user = userBean.createUserWithRole(
                    userCreateDTO.getUsername(),
                    userCreateDTO.getName(),
                    userCreateDTO.getEmail(),
                    role,
                    adminUsername,
                    ipAddress
            );

            return Response.status(Response.Status.CREATED)
                    .entity(UserDTO.from(user)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage()).build();
        } catch (MyEntityExistsException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(e.getMessage()).build();
        }
    }




    /**
     * EP05: List all users with optional role filter and pagination.
     * Default: 20 users per page, max: 100.
     */
    @GET
    @Path("users")
    public Response getAllUsers(
            @QueryParam("role") String role,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        
        // Enforce page bounds
        page = Math.max(0, page);
        size = Math.min(Math.max(1, size), MAX_PAGE_SIZE_USERS);
        
        var users = (role != null && !role.isBlank()) 
            ? userBean.findAllByRole(role, page, size)
            : userBean.findAll(page, size);
        
        long total = (role != null && !role.isBlank())
            ? userBean.countByRole(role)
            : userBean.countAll();
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", UserDTO.from(users));
        response.put("page", page);
        response.put("size", size);
        response.put("total", total);
        response.put("totalPages", (int) Math.ceil((double) total / size));
        
        return Response.ok(response).build();
    }

    /**
     * EP06: Get detailed info for a specific user.
     */
    @GET
    @Path("users/{username}")
    public Response getUser(@PathParam("username") String username) {
        try {
            var user = userBean.findOrFail(username);
            return Response.ok(UserDTO.from(user)).build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage()).build();
        }
    }

    /**
     * EP07: Update user details (name, email) and optionally role.
     */
    @PUT
    @Path("users/{username}")
    public Response updateUser(@PathParam("username") String username, UserDTO userDTO) {
        try {
            String adminUsername = securityContext.getUserPrincipal().getName();
            String ipAddress = getClientIpAddress();

            // Update basic details
            userBean.updateUserDetails(username, userDTO.getName(), userDTO.getEmail(), adminUsername, ipAddress);

            // Update role if provided
            if (userDTO.getRole() != null && !userDTO.getRole().isBlank()) {
                // Validate role before calling bean to avoid EJBException wrapping logic
                String newRole = userDTO.getRole();
                if (!newRole.equalsIgnoreCase("Administrator") && 
                    !newRole.equalsIgnoreCase("Responsible") && 
                    !newRole.equalsIgnoreCase("Collaborator") && 
                    !newRole.equalsIgnoreCase("User")) {
                    return Response.status(Response.Status.BAD_REQUEST)
                            .entity("Invalid role: " + newRole).build();
                }

                try {
                    userBean.changeUserRole(username, newRole, adminUsername, ipAddress);
                } catch (IllegalArgumentException e) {
                    return Response.status(Response.Status.BAD_REQUEST)
                            .entity(e.getMessage()).build();
                }
            }

            // Return only the updated data to save bandwidth
            var updatedUser = userBean.findOrFail(username);
            return Response.ok(UserDTO.from(updatedUser)).build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }



    /**
     * EP08: Activate a user account.
     */
    @PATCH
    @Path("users/{username}/activate")
    public Response activateUser(@PathParam("username") String username) {
        try {
            String adminUsername = securityContext.getUserPrincipal().getName();
            String ipAddress = getClientIpAddress();
            
            userBean.activateUser(username, adminUsername, ipAddress);
            var user = userBean.find(username);
            return Response.ok(UserDTO.from(user)).build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage()).build();
        }
    }

    /**
     * EP08: Deactivate a user account.
     */
    @PATCH
    @Path("users/{username}/deactivate")
    public Response deactivateUser(@PathParam("username") String username) {
        try {
            String adminUsername = securityContext.getUserPrincipal().getName();
            String ipAddress = getClientIpAddress();
            
            userBean.deactivateUser(username, adminUsername, ipAddress);
            var user = userBean.find(username);
            return Response.ok(UserDTO.from(user)).build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage()).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage()).build();
        }
    }

    /**
     * EP09: Delete a user permanently.
     * User content (publications, comments, ratings) is preserved with NULL author.
     */
    @DELETE
    @Path("users/{username}")
    public Response deleteUser(@PathParam("username") String username) {
        try {
            String adminUsername = securityContext.getUserPrincipal().getName();
            String ipAddress = getClientIpAddress();
            
            userBean.deleteUser(username, adminUsername, ipAddress);
            return Response.noContent().build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage()).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage()).build();
        }
    }

    // ==================== AUDIT LOGS ====================

    /**
     * EP10: Get audit logs with combined filters (AND logic) and pagination.
     * Multiple filters can be applied simultaneously.
     * Default: 50 logs per page, max: 200.
     */
    @GET
    @Path("audit-logs")
    public Response getAuditLogs(
            @QueryParam("admin") String adminFilter,
            @QueryParam("target") String targetFilter,
            @QueryParam("action") String actionFilter,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("50") int size) {
        
        // Enforce page bounds
        page = Math.max(0, page);
        size = Math.min(Math.max(1, size), MAX_PAGE_SIZE_LOGS);
        
        var logs = auditLogBean.findWithFilters(adminFilter, targetFilter, actionFilter, page, size);
        long total = auditLogBean.countWithFilters(adminFilter, targetFilter, actionFilter);
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", AuditLogDTO.from(logs));
        response.put("page", page);
        response.put("size", size);
        response.put("total", total);
        response.put("totalPages", (int) Math.ceil((double) total / size));
        
        return Response.ok(response).build();
    }
    /**
     * Get combined activity logs for a specific user.
     * Combines PublicationLog (user's own activity) and AuditLog (admin actions on user).
     */
    @GET
    @Path("users/{username}/activity")
    public Response getUserActivity(
            @PathParam("username") String username,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("50") int size) {
        try {
            userBean.findOrFail(username); // Verify user exists
            
            // Enforce page bounds
            page = Math.max(0, page);
            size = Math.min(Math.max(1, size), MAX_PAGE_SIZE_LOGS);
            
            // Get user's publication activity (actions performed by user)
            var publicationLogs = publicationLogBean.findWithFilters(username, null, null, 0, 100);
            
            // Get admin actions on this user (user as target)
            var auditLogs = auditLogBean.findWithFilters(null, username, null, 0, 100);
            
            // Combine and convert to unified format
            List<Map<String, Object>> combined = new java.util.ArrayList<>();
            
            // Add publication logs
            for (var log : publicationLogs) {
                Map<String, Object> entry = new HashMap<>();
                entry.put("id", "pub_" + log.getId());
                entry.put("action", log.getAction());
                entry.put("details", log.getDetails());
                entry.put("timestamp", log.getTimestamp() != null ? log.getTimestamp().toString() : null);
                entry.put("type", "publication");
                entry.put("targetPublicationId", log.getTargetPublicationId());
                combined.add(entry);
            }
            
            // Add audit logs
            for (var log : auditLogs) {
                Map<String, Object> entry = new HashMap<>();
                entry.put("id", "audit_" + log.getId());
                entry.put("action", log.getAction());
                entry.put("details", log.getDetails());
                entry.put("timestamp", log.getTimestamp() != null ? log.getTimestamp().toString() : null);
                entry.put("type", "admin");
                entry.put("adminUsername", log.getAdminUsername());
                combined.add(entry);
            }
            
            // Sort by timestamp descending
            combined.sort((a, b) -> {
                String tsA = (String) a.get("timestamp");
                String tsB = (String) b.get("timestamp");
                if (tsA == null && tsB == null) return 0;
                if (tsA == null) return 1;
                if (tsB == null) return -1;
                return tsB.compareTo(tsA);
            });
            
            // Paginate
            long total = combined.size();
            int fromIndex = Math.min(page * size, combined.size());
            int toIndex = Math.min(fromIndex + size, combined.size());
            List<Map<String, Object>> paginated = combined.subList(fromIndex, toIndex);
            
            Map<String, Object> response = new HashMap<>();
            response.put("data", paginated);
            response.put("page", page);
            response.put("size", size);
            response.put("total", total);
            response.put("totalPages", (int) Math.ceil((double) total / size));
            
            return Response.ok(response).build();
        } catch (MyEntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage()).build();
        }
    }

    // ==================== SYSTEM STATS ====================

    /**
     * Get system statistics (optimized - single query).
     * Returns total users, active/inactive counts, and breakdown by role.
     */
    @GET
    @Path("stats")
    public Response getSystemStats() {
        // Uses optimized single-query implementation in UserBean
        return Response.ok(userBean.getSystemStats()).build();
    }

    // ==================== EXTENDED STATISTICS ====================

    /**
     * Get extended statistics with all platform metrics.
     * Includes users, publications, ratings, comments, tags, and weekly trends.
     */
    @GET
    @Path("stats/extended")
    public Response getExtendedStats() {
        return Response.ok(statisticsBean.getExtendedStats()).build();
    }

    /**
     * Get activity timeline data for charts.
     * 
     * @param period "7d" (7 days), "30d" (30 days), "12m" (12 months), or "custom"
     * @param startDate Start date for custom period (format: yyyy-MM-dd)
     * @param endDate End date for custom period (format: yyyy-MM-dd)
     */
    @GET
    @Path("stats/timeline")
    public Response getActivityTimeline(
            @QueryParam("period") @DefaultValue("7d") String period,
            @QueryParam("startDate") String startDate,
            @QueryParam("endDate") String endDate) {
        
        LocalDate start = null;
        LocalDate end = null;
        
        if ("custom".equals(period)) {
            try {
                if (startDate != null && !startDate.isBlank()) {
                    start = LocalDate.parse(startDate);
                }
                if (endDate != null && !endDate.isBlank()) {
                    end = LocalDate.parse(endDate);
                }
            } catch (DateTimeParseException e) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Invalid date format. Use yyyy-MM-dd").build();
            }
        }
        
        var timeline = statisticsBean.getActivityTimeline(period, start, end);
        return Response.ok(timeline).build();
    }

    /**
     * Get distribution data for pie/donut charts.
     * Includes: users by role, publications by area, rating distribution.
     */
    @GET
    @Path("stats/distributions")
    public Response getDistributions() {
        return Response.ok(statisticsBean.getDistributions()).build();
    }

    /**
     * Get leaderboard data for top publications, users, and tags.
     * 
     * @param limit Maximum number of items per leaderboard (default: 10, max: 50)
     */
    @GET
    @Path("stats/leaderboards")
    public Response getLeaderboards(
            @QueryParam("limit") @DefaultValue("10") int limit) {
        
        limit = Math.min(Math.max(1, limit), 50);
        return Response.ok(statisticsBean.getLeaderboards(limit)).build();
    }

    /**
     * Get recent platform activity for the live feed.
     * 
     * @param limit Maximum number of activity items (default: 20, max: 100)
     */
    @GET
    @Path("stats/live-activity")
    public Response getLiveActivity(
            @QueryParam("limit") @DefaultValue("20") int limit) {
        
        limit = Math.min(Math.max(1, limit), 100);
        return Response.ok(statisticsBean.getLiveActivity(limit)).build();
    }

    /**
     * Generate AI insights from platform statistics.
     * Uses Ollama to analyze current statistics and provide actionable insights.
     */
    @POST
    @Path("stats/ai-insights")
    public Response generateAIInsights() {
        // Check if Ollama is available
        if (!ollamaClient.isAvailable()) {
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                    .entity(Map.of(
                        "error", "AI service unavailable",
                        "message", "The AI service (Ollama) is not currently available. Please try again later."
                    )).build();
        }

        // Get current statistics
        Map<String, Object> stats = statisticsBean.getExtendedStats();
        Map<String, Object> distributions = statisticsBean.getDistributions();
        Map<String, Object> leaderboards = statisticsBean.getLeaderboards(5);

        // Combine stats for AI analysis
        Map<String, Object> combinedStats = new HashMap<>();
        combinedStats.put("overview", stats);
        combinedStats.put("distributions", distributions);
        combinedStats.put("topPerformers", leaderboards);

        // Convert to JSON string for the AI
        String statsJson = combinedStats.toString();

        // Generate insights
        String insights = ollamaClient.generateStatisticsInsights(statsJson);

        if (insights == null || insights.isBlank()) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of(
                        "error", "Failed to generate insights",
                        "message", "The AI service was unable to generate insights. Please try again."
                    )).build();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("insights", insights);
        response.put("generatedAt", java.time.LocalDateTime.now().toString());
        response.put("aiModel", "llama3.2:1b");

        return Response.ok(response).build();
    }

    /**
     * Export statistics as CSV.
     * Returns a CSV file with current platform statistics.
     */
    @GET
    @Path("stats/export")
    @Produces("text/csv")
    public Response exportStats() {
        Map<String, Object> stats = statisticsBean.getExtendedStats();
        Map<String, Object> distributions = statisticsBean.getDistributions();

        StringBuilder csv = new StringBuilder();
        csv.append("Metric,Value\n");

        // Add overview stats
        csv.append("Total Users,").append(stats.get("totalUsers")).append("\n");
        csv.append("Active Users,").append(stats.get("activeUsers")).append("\n");
        csv.append("Inactive Users,").append(stats.get("inactiveUsers")).append("\n");
        csv.append("Total Publications,").append(stats.get("totalPublications")).append("\n");
        csv.append("Visible Publications,").append(stats.get("visiblePublications")).append("\n");
        csv.append("Hidden Publications,").append(stats.get("hiddenPublications")).append("\n");
        csv.append("Confidential Publications,").append(stats.get("confidentialPublications")).append("\n");
        csv.append("Average Rating,").append(String.format("%.2f", stats.get("averageRating"))).append("\n");
        csv.append("Total Ratings,").append(stats.get("totalRatings")).append("\n");
        csv.append("Total Comments,").append(stats.get("totalComments")).append("\n");
        csv.append("Total Tags,").append(stats.get("totalTags")).append("\n");
        csv.append("Total Subscriptions,").append(stats.get("totalSubscriptions")).append("\n");
        csv.append("Publications with AI Summary,").append(stats.get("publicationsWithAISummary")).append("\n");
        csv.append("Uploads This Week,").append(stats.get("uploadsThisWeek")).append("\n");
        csv.append("Ratings This Week,").append(stats.get("ratingsThisWeek")).append("\n");
        csv.append("Comments This Week,").append(stats.get("commentsThisWeek")).append("\n");

        // Add users by role
        csv.append("\nUsers by Role\n");
        @SuppressWarnings("unchecked")
        Map<String, Long> usersByRole = (Map<String, Long>) stats.get("usersByRole");
        for (Map.Entry<String, Long> entry : usersByRole.entrySet()) {
            csv.append(entry.getKey()).append(",").append(entry.getValue()).append("\n");
        }

        // Add rating distribution
        csv.append("\nRating Distribution\n");
        @SuppressWarnings("unchecked")
        Map<Integer, Long> ratingDist = (Map<Integer, Long>) distributions.get("ratingDistribution");
        for (Map.Entry<Integer, Long> entry : ratingDist.entrySet()) {
            csv.append(entry.getKey()).append(" Stars,").append(entry.getValue()).append("\n");
        }

        // Add publications by area
        csv.append("\nPublications by Scientific Area\n");
        @SuppressWarnings("unchecked")
        Map<String, Long> pubsByArea = (Map<String, Long>) distributions.get("publicationsByArea");
        for (Map.Entry<String, Long> entry : pubsByArea.entrySet()) {
            csv.append(entry.getKey()).append(",").append(entry.getValue()).append("\n");
        }

        String filename = "platform-statistics-" + LocalDate.now() + ".csv";
        return Response.ok(csv.toString())
                .header("Content-Disposition", "attachment; filename=\"" + filename + "\"")
                .build();
    }

    // ==================== HELPER METHODS ====================

    /**
     * Extract client IP address from request.
     * Handles X-Forwarded-For header for reverse proxy scenarios.
     */
    private String getClientIpAddress() {
        if (httpRequest == null) {
            return null;
        }
        
        // Check for proxy headers first
        String ip = httpRequest.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = httpRequest.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = httpRequest.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = httpRequest.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = httpRequest.getRemoteAddr();
        }
        
        // X-Forwarded-For can contain multiple IPs (client, proxy1, proxy2...)
        // The first one is the original client IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip;
    }
}
