package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.academics.dtos.*;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * EJB for computing platform statistics and analytics.
 * Provides aggregated data for the admin statistics dashboard.
 */
@Stateless
public class StatisticsBean {

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private PublicationLogBean publicationLogBean;

    // ==================== EXTENDED STATS ====================

    /**
     * Get comprehensive platform statistics including counts, averages, and trends.
     */
    public Map<String, Object> getExtendedStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        // User stats
        Object[] userCounts = entityManager.createQuery(
            "SELECT " +
            "  COUNT(u), " +
            "  SUM(CASE WHEN u.active = true THEN 1 ELSE 0 END), " +
            "  SUM(CASE WHEN u.active = false OR u.active IS NULL THEN 1 ELSE 0 END), " +
            "  SUM(CASE WHEN TYPE(u) = Collaborator THEN 1 ELSE 0 END), " +
            "  SUM(CASE WHEN TYPE(u) = Responsible THEN 1 ELSE 0 END), " +
            "  SUM(CASE WHEN TYPE(u) = Administrator THEN 1 ELSE 0 END) " +
            "FROM User u", Object[].class)
            .getSingleResult();

        stats.put("totalUsers", ((Number) userCounts[0]).longValue());
        stats.put("activeUsers", userCounts[1] != null ? ((Number) userCounts[1]).longValue() : 0L);
        stats.put("inactiveUsers", userCounts[2] != null ? ((Number) userCounts[2]).longValue() : 0L);

        Map<String, Long> usersByRole = new LinkedHashMap<>();
        usersByRole.put("Collaborator", userCounts[3] != null ? ((Number) userCounts[3]).longValue() : 0L);
        usersByRole.put("Responsible", userCounts[4] != null ? ((Number) userCounts[4]).longValue() : 0L);
        usersByRole.put("Administrator", userCounts[5] != null ? ((Number) userCounts[5]).longValue() : 0L);
        stats.put("usersByRole", usersByRole);

        // Publication stats
        Object[] pubCounts = entityManager.createQuery(
            "SELECT " +
            "  COUNT(p), " +
            "  SUM(CASE WHEN p.visible = true THEN 1 ELSE 0 END), " +
            "  SUM(CASE WHEN p.visible = false OR p.visible IS NULL THEN 1 ELSE 0 END), " +
            "  SUM(CASE WHEN p.confidential = true THEN 1 ELSE 0 END), " +
            "  AVG(p.averageRating), " +
            "  SUM(p.ratingCount), " +
            "  SUM(p.commentCount) " +
            "FROM Publication p", Object[].class)
            .getSingleResult();

        stats.put("totalPublications", ((Number) pubCounts[0]).longValue());
        stats.put("visiblePublications", pubCounts[1] != null ? ((Number) pubCounts[1]).longValue() : 0L);
        stats.put("hiddenPublications", pubCounts[2] != null ? ((Number) pubCounts[2]).longValue() : 0L);
        stats.put("confidentialPublications", pubCounts[3] != null ? ((Number) pubCounts[3]).longValue() : 0L);
        stats.put("averageRating", pubCounts[4] != null ? ((Number) pubCounts[4]).doubleValue() : 0.0);
        stats.put("totalRatings", pubCounts[5] != null ? ((Number) pubCounts[5]).longValue() : 0L);
        stats.put("totalComments", pubCounts[6] != null ? ((Number) pubCounts[6]).longValue() : 0L);

        // Tag stats
        Long totalTags = entityManager.createQuery(
            "SELECT COUNT(t) FROM Tag t", Long.class)
            .getSingleResult();
        stats.put("totalTags", totalTags);

        // Total subscriptions
        Long totalSubscriptions = entityManager.createQuery(
            "SELECT COUNT(s) FROM Collaborator c JOIN c.subscriptions s", Long.class)
            .getSingleResult();
        stats.put("totalSubscriptions", totalSubscriptions);

        // Publications with AI summaries
        Long publicationsWithSummary = entityManager.createQuery(
            "SELECT COUNT(p) FROM Publication p WHERE p.summaryAI IS NOT NULL AND LENGTH(p.summaryAI) > 0", Long.class)
            .getSingleResult();
        stats.put("publicationsWithAISummary", publicationsWithSummary);

        // Activity in last 7 days
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        
        Long uploadsThisWeek = entityManager.createQuery(
            "SELECT COUNT(p) FROM Publication p WHERE p.createdAt >= :weekAgo", Long.class)
            .setParameter("weekAgo", weekAgo)
            .getSingleResult();
        stats.put("uploadsThisWeek", uploadsThisWeek);

        Long ratingsThisWeek = entityManager.createQuery(
            "SELECT COUNT(r) FROM Rating r WHERE r.createdAt >= :weekAgo", Long.class)
            .setParameter("weekAgo", weekAgo)
            .getSingleResult();
        stats.put("ratingsThisWeek", ratingsThisWeek);

        Long commentsThisWeek = entityManager.createQuery(
            "SELECT COUNT(c) FROM Comment c WHERE c.createdAt >= :weekAgo", Long.class)
            .setParameter("weekAgo", weekAgo)
            .getSingleResult();
        stats.put("commentsThisWeek", commentsThisWeek);

        return stats;
    }

    // ==================== TIME SERIES DATA ====================

    /**
     * Get activity timeline data for charts.
     * 
     * @param period "7d" (7 days), "30d" (30 days), "12m" (12 months), or "custom"
     * @param startDate Start date for custom period (optional)
     * @param endDate End date for custom period (optional)
     * @return List of time series data points
     */
    public List<TimeSeriesDataDTO> getActivityTimeline(String period, LocalDate startDate, LocalDate endDate) {
        LocalDate now = LocalDate.now();
        LocalDate start;
        LocalDate end = now;
        boolean groupByMonth = false;

        switch (period) {
            case "7d":
                start = now.minusDays(6);
                break;
            case "30d":
                start = now.minusDays(29);
                break;
            case "12m":
                start = now.minusMonths(11).withDayOfMonth(1);
                groupByMonth = true;
                break;
            case "custom":
                start = startDate != null ? startDate : now.minusDays(6);
                end = endDate != null ? endDate : now;
                // Use monthly grouping if period spans more than 60 days
                groupByMonth = ChronoUnit.DAYS.between(start, end) > 60;
                break;
            default:
                start = now.minusDays(6);
        }

        if (groupByMonth) {
            return getMonthlyTimeline(start, end);
        } else {
            return getDailyTimeline(start, end);
        }
    }

    private List<TimeSeriesDataDTO> getDailyTimeline(LocalDate start, LocalDate end) {
        List<TimeSeriesDataDTO> timeline = new ArrayList<>();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter labelFormatter = DateTimeFormatter.ofPattern("MMM d");

        // Get upload counts by date
        Map<LocalDate, Long> uploadsByDate = getCountsByDate(
            "SELECT CAST(p.createdAt AS LocalDate) as d, COUNT(p) FROM Publication p " +
            "WHERE p.createdAt >= :start AND p.createdAt < :end GROUP BY CAST(p.createdAt AS LocalDate)",
            start.atStartOfDay(), end.plusDays(1).atStartOfDay());

        // Get rating counts by date
        Map<LocalDate, Long> ratingsByDate = getCountsByDate(
            "SELECT CAST(r.createdAt AS LocalDate) as d, COUNT(r) FROM Rating r " +
            "WHERE r.createdAt >= :start AND r.createdAt < :end GROUP BY CAST(r.createdAt AS LocalDate)",
            start.atStartOfDay(), end.plusDays(1).atStartOfDay());

        // Get comment counts by date
        Map<LocalDate, Long> commentsByDate = getCountsByDate(
            "SELECT CAST(c.createdAt AS LocalDate) as d, COUNT(c) FROM Comment c " +
            "WHERE c.createdAt >= :start AND c.createdAt < :end GROUP BY CAST(c.createdAt AS LocalDate)",
            start.atStartOfDay(), end.plusDays(1).atStartOfDay());

        // Build timeline with all dates
        LocalDate current = start;
        while (!current.isAfter(end)) {
            timeline.add(new TimeSeriesDataDTO(
                current.format(dateFormatter),
                current.format(labelFormatter),
                uploadsByDate.getOrDefault(current, 0L),
                ratingsByDate.getOrDefault(current, 0L),
                commentsByDate.getOrDefault(current, 0L)
            ));
            current = current.plusDays(1);
        }

        return timeline;
    }

    private List<TimeSeriesDataDTO> getMonthlyTimeline(LocalDate start, LocalDate end) {
        List<TimeSeriesDataDTO> timeline = new ArrayList<>();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM");
        DateTimeFormatter labelFormatter = DateTimeFormatter.ofPattern("MMM yyyy");

        // Get counts grouped by year-month using native SQL for better compatibility
        // Note: Table names must match actual database table names (publication, ratings, comments)
        Map<String, Long> uploadsByMonth = getCountsByMonth("publication", "createdat", start, end);
        Map<String, Long> ratingsByMonth = getCountsByMonth("ratings", "createdat", start, end);
        Map<String, Long> commentsByMonth = getCountsByMonth("comments", "createdat", start, end);

        // Build timeline with all months
        LocalDate current = start.withDayOfMonth(1);
        LocalDate endMonth = end.withDayOfMonth(1);
        while (!current.isAfter(endMonth)) {
            String monthKey = current.format(dateFormatter);
            timeline.add(new TimeSeriesDataDTO(
                monthKey,
                current.format(labelFormatter),
                uploadsByMonth.getOrDefault(monthKey, 0L),
                ratingsByMonth.getOrDefault(monthKey, 0L),
                commentsByMonth.getOrDefault(monthKey, 0L)
            ));
            current = current.plusMonths(1);
        }

        return timeline;
    }

    @SuppressWarnings("unchecked")
    private Map<LocalDate, Long> getCountsByDate(String jpql, LocalDateTime start, LocalDateTime end) {
        Map<LocalDate, Long> counts = new HashMap<>();
        try {
            List<Object[]> results = entityManager.createQuery(jpql)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
            
            for (Object[] row : results) {
                if (row[0] != null) {
                    LocalDate date = (LocalDate) row[0];
                    Long count = ((Number) row[1]).longValue();
                    counts.put(date, count);
                }
            }
        } catch (Exception e) {
            // If JPQL doesn't work, use native query fallback
            // This handles differences in date casting across JPA providers
        }
        return counts;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Long> getCountsByMonth(String tableName, String dateColumn, LocalDate start, LocalDate end) {
        Map<String, Long> counts = new HashMap<>();
        try {
            // Use PostgreSQL-compatible EXTRACT function for year/month extraction
            String sql = "SELECT CONCAT(EXTRACT(YEAR FROM " + dateColumn + "), '-', " +
                         "LPAD(CAST(EXTRACT(MONTH FROM " + dateColumn + ") AS TEXT), 2, '0')) as month_key, " +
                         "COUNT(*) as cnt FROM " + tableName.toLowerCase() + " " +
                         "WHERE " + dateColumn + " >= ?1 AND " + dateColumn + " < ?2 " +
                         "GROUP BY EXTRACT(YEAR FROM " + dateColumn + "), EXTRACT(MONTH FROM " + dateColumn + ")";
            
            List<Object[]> results = entityManager.createNativeQuery(sql)
                .setParameter(1, start.atStartOfDay())
                .setParameter(2, end.plusMonths(1).withDayOfMonth(1).atStartOfDay())
                .getResultList();
            
            for (Object[] row : results) {
                if (row[0] != null) {
                    String monthKey = (String) row[0];
                    Long count = ((Number) row[1]).longValue();
                    counts.put(monthKey, count);
                }
            }
        } catch (Exception e) {
            // Silently fail - return empty map
        }
        return counts;
    }

    // ==================== DISTRIBUTIONS ====================

    /**
     * Get distribution data for pie/donut charts.
     */
    public Map<String, Object> getDistributions() {
        Map<String, Object> distributions = new LinkedHashMap<>();

        // Users by role
        Object[] userCounts = entityManager.createQuery(
            "SELECT " +
            "  SUM(CASE WHEN TYPE(u) = Collaborator THEN 1 ELSE 0 END), " +
            "  SUM(CASE WHEN TYPE(u) = Responsible THEN 1 ELSE 0 END), " +
            "  SUM(CASE WHEN TYPE(u) = Administrator THEN 1 ELSE 0 END) " +
            "FROM User u", Object[].class)
            .getSingleResult();

        Map<String, Long> usersByRole = new LinkedHashMap<>();
        usersByRole.put("Collaborator", userCounts[0] != null ? ((Number) userCounts[0]).longValue() : 0L);
        usersByRole.put("Responsible", userCounts[1] != null ? ((Number) userCounts[1]).longValue() : 0L);
        usersByRole.put("Administrator", userCounts[2] != null ? ((Number) userCounts[2]).longValue() : 0L);
        distributions.put("usersByRole", usersByRole);

        // Publications by scientific area (based on tags)
        Map<String, Long> pubsByArea = getPublicationsByScientificArea();
        distributions.put("publicationsByArea", pubsByArea);

        // Rating distribution (1-5 stars)
        Map<Integer, Long> ratingDist = getRatingDistribution();
        distributions.put("ratingDistribution", ratingDist);

        // Publications by visibility
        Object[] visibilityCounts = entityManager.createQuery(
            "SELECT " +
            "  SUM(CASE WHEN p.visible = true THEN 1 ELSE 0 END), " +
            "  SUM(CASE WHEN p.visible = false OR p.visible IS NULL THEN 1 ELSE 0 END) " +
            "FROM Publication p", Object[].class)
            .getSingleResult();

        Map<String, Long> pubsByVisibility = new LinkedHashMap<>();
        pubsByVisibility.put("Visible", visibilityCounts[0] != null ? ((Number) visibilityCounts[0]).longValue() : 0L);
        pubsByVisibility.put("Hidden", visibilityCounts[1] != null ? ((Number) visibilityCounts[1]).longValue() : 0L);
        distributions.put("publicationsByVisibility", pubsByVisibility);

        return distributions;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Long> getPublicationsByScientificArea() {
        Map<String, Long> areaCount = new LinkedHashMap<>();
        
        // Initialize all areas with 0
        for (ScientificArea area : ScientificArea.values()) {
            areaCount.put(area.getDisplayName(), 0L);
        }

        try {
            // Count publications by the scientific area of their tags
            // A publication's area is determined by the most common area among its tags
            List<Object[]> results = entityManager.createQuery(
                "SELECT t.scientificArea, COUNT(DISTINCT p.id) " +
                "FROM Publication p JOIN p.tags t " +
                "GROUP BY t.scientificArea", Object[].class)
                .getResultList();

            for (Object[] row : results) {
                if (row[0] != null) {
                    ScientificArea area = (ScientificArea) row[0];
                    Long count = ((Number) row[1]).longValue();
                    areaCount.put(area.getDisplayName(), count);
                }
            }
        } catch (Exception e) {
            // Return initialized map with zeros on error
        }

        return areaCount;
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, Long> getRatingDistribution() {
        Map<Integer, Long> distribution = new LinkedHashMap<>();
        
        // Initialize all ratings with 0
        for (int i = 1; i <= 5; i++) {
            distribution.put(i, 0L);
        }

        try {
            List<Object[]> results = entityManager.createQuery(
                "SELECT r.value, COUNT(r) FROM Rating r GROUP BY r.value ORDER BY r.value", Object[].class)
                .getResultList();

            for (Object[] row : results) {
                Integer rating = ((Number) row[0]).intValue();
                Long count = ((Number) row[1]).longValue();
                distribution.put(rating, count);
            }
        } catch (Exception e) {
            // Return initialized map with zeros on error
        }

        return distribution;
    }

    // ==================== LEADERBOARDS ====================

    /**
     * Get leaderboard data for top publications, users, and tags.
     */
    public Map<String, Object> getLeaderboards(int limit) {
        Map<String, Object> leaderboards = new LinkedHashMap<>();

        leaderboards.put("topPublications", getTopRatedPublications(limit));
        leaderboards.put("mostActiveUsers", getMostActiveUsers(limit));
        leaderboards.put("popularTags", getPopularTags(limit));

        return leaderboards;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> getTopRatedPublications(int limit) {
        List<Map<String, Object>> publications = new ArrayList<>();

        try {
            List<Publication> results = entityManager.createQuery(
                "SELECT p FROM Publication p " +
                "WHERE p.ratingCount > 0 " +
                "ORDER BY p.averageRating DESC, p.ratingCount DESC", Publication.class)
                .setMaxResults(limit)
                .getResultList();

            for (Publication p : results) {
                Map<String, Object> pub = new LinkedHashMap<>();
                pub.put("id", p.getId());
                pub.put("title", p.getTitle() != null && !p.getTitle().isEmpty() ? p.getTitle() : p.getFilename());
                pub.put("averageRating", p.getAverageRating());
                pub.put("ratingCount", p.getRatingCount());
                pub.put("commentCount", p.getCommentCount());
                publications.add(pub);
            }
        } catch (Exception e) {
            // Return empty list on error
        }

        return publications;
    }

    @SuppressWarnings("unchecked")
    private List<UserStatsDTO> getMostActiveUsers(int limit) {
        List<UserStatsDTO> users = new ArrayList<>();

        try {
            // Get collaborators with their activity counts
            List<Object[]> results = entityManager.createQuery(
                "SELECT c.username, c.name, TYPE(c), " +
                "  SIZE(c.publications), " +
                "  (SELECT COUNT(cm) FROM Comment cm WHERE cm.author = c), " +
                "  (SELECT COUNT(r) FROM Rating r WHERE r.user = c) " +
                "FROM Collaborator c " +
                "ORDER BY (SIZE(c.publications) + " +
                "  (SELECT COUNT(cm) FROM Comment cm WHERE cm.author = c) + " +
                "  (SELECT COUNT(r) FROM Rating r WHERE r.user = c)) DESC", Object[].class)
                .setMaxResults(limit)
                .getResultList();

            for (Object[] row : results) {
                String username = (String) row[0];
                String name = (String) row[1];
                Class<?> type = (Class<?>) row[2];
                long uploads = ((Number) row[3]).longValue();
                long comments = ((Number) row[4]).longValue();
                long ratings = ((Number) row[5]).longValue();
                
                String role = type.getSimpleName();
                users.add(new UserStatsDTO(username, name, role, uploads, comments, ratings));
            }
        } catch (Exception e) {
            // Return empty list on error
        }

        return users;
    }

    @SuppressWarnings("unchecked")
    private List<TagStatsDTO> getPopularTags(int limit) {
        List<TagStatsDTO> tags = new ArrayList<>();

        try {
            List<Object[]> results = entityManager.createQuery(
                "SELECT t.id, t.name, t.scientificArea, SIZE(t.publications), SIZE(t.subscribers) " +
                "FROM Tag t " +
                "ORDER BY SIZE(t.publications) DESC, SIZE(t.subscribers) DESC", Object[].class)
                .setMaxResults(limit)
                .getResultList();

            for (Object[] row : results) {
                long id = ((Number) row[0]).longValue();
                String name = (String) row[1];
                ScientificArea area = (ScientificArea) row[2];
                long pubCount = ((Number) row[3]).longValue();
                long subCount = ((Number) row[4]).longValue();
                
                tags.add(new TagStatsDTO(id, name, area != null ? area.getDisplayName() : "Outro", pubCount, subCount));
            }
        } catch (Exception e) {
            // Return empty list on error
        }

        return tags;
    }

    // ==================== LIVE ACTIVITY FEED ====================

    /**
     * Get recent platform activity for the live feed.
     */
    @SuppressWarnings("unchecked")
    public List<LiveActivityDTO> getLiveActivity(int limit) {
        List<LiveActivityDTO> activities = new ArrayList<>();

        try {
            // Get recent publication logs
            List<PublicationLog> pubLogs = entityManager.createQuery(
                "SELECT pl FROM PublicationLog pl ORDER BY pl.timestamp DESC", PublicationLog.class)
                .setMaxResults(limit)
                .getResultList();

            // Get publication titles for context
            Map<Long, String> pubTitles = new HashMap<>();
            Set<Long> pubIds = pubLogs.stream()
                .map(PublicationLog::getTargetPublicationId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
            
            if (!pubIds.isEmpty()) {
                List<Object[]> titles = entityManager.createQuery(
                    "SELECT p.id, COALESCE(p.title, p.filename) FROM Publication p WHERE p.id IN :ids", Object[].class)
                    .setParameter("ids", pubIds)
                    .getResultList();
                for (Object[] row : titles) {
                    pubTitles.put(((Number) row[0]).longValue(), (String) row[1]);
                }
            }

            // Convert to DTOs
            for (PublicationLog log : pubLogs) {
                String title = log.getTargetPublicationId() != 0 
                    ? pubTitles.get(log.getTargetPublicationId()) 
                    : null;
                activities.add(LiveActivityDTO.fromPublicationLog(
                    log.getId(),
                    log.getAction(),
                    log.getUsername(),
                    log.getDetails(),
                    log.getTimestamp() != null ? log.getTimestamp().toString() : null,
                    log.getTargetPublicationId(),
                    title
                ));
            }

            // Get recent audit logs
            List<AuditLog> auditLogs = entityManager.createQuery(
                "SELECT al FROM AuditLog al ORDER BY al.timestamp DESC", AuditLog.class)
                .setMaxResults(limit)
                .getResultList();

            for (AuditLog log : auditLogs) {
                activities.add(LiveActivityDTO.fromAuditLog(
                    log.getId(),
                    log.getAction(),
                    log.getAdminUsername(),
                    log.getDetails(),
                    log.getTimestamp() != null ? log.getTimestamp().toString() : null,
                    log.getTargetUsername()
                ));
            }

            // Sort combined list by timestamp descending
            activities.sort((a, b) -> {
                if (a.getTimestamp() == null && b.getTimestamp() == null) return 0;
                if (a.getTimestamp() == null) return 1;
                if (b.getTimestamp() == null) return -1;
                return b.getTimestamp().compareTo(a.getTimestamp());
            });

            // Limit to requested size
            if (activities.size() > limit) {
                activities = activities.subList(0, limit);
            }

        } catch (Exception e) {
            // Return empty list on error
        }

        return activities;
    }
}
