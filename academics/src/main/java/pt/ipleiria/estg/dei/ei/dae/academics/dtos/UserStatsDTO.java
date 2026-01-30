package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

/**
 * DTO representing user statistics for leaderboards.
 * Shows user activity metrics.
 */
public class UserStatsDTO {
    
    private String username;
    private String name;
    private String role;
    private long uploadCount;
    private long commentCount;
    private long ratingCount;
    private long totalActions;
    
    public UserStatsDTO() {
    }
    
    public UserStatsDTO(String username, String name, String role, 
                        long uploadCount, long commentCount, long ratingCount) {
        this.username = username;
        this.name = name;
        this.role = role;
        this.uploadCount = uploadCount;
        this.commentCount = commentCount;
        this.ratingCount = ratingCount;
        this.totalActions = uploadCount + commentCount + ratingCount;
    }
    
    // Getters and setters
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public long getUploadCount() {
        return uploadCount;
    }
    
    public void setUploadCount(long uploadCount) {
        this.uploadCount = uploadCount;
    }
    
    public long getCommentCount() {
        return commentCount;
    }
    
    public void setCommentCount(long commentCount) {
        this.commentCount = commentCount;
    }
    
    public long getRatingCount() {
        return ratingCount;
    }
    
    public void setRatingCount(long ratingCount) {
        this.ratingCount = ratingCount;
    }
    
    public long getTotalActions() {
        return totalActions;
    }
    
    public void setTotalActions(long totalActions) {
        this.totalActions = totalActions;
    }
}
