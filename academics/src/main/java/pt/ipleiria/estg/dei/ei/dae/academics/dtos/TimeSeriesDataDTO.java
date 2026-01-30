package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

/**
 * DTO representing a data point in a time series chart.
 * Used for activity timeline statistics.
 */
public class TimeSeriesDataDTO {
    
    private String date;      // ISO date string (e.g., "2024-01-15" or "2024-01")
    private String label;     // Human-readable label (e.g., "Jan 15" or "January")
    private long uploads;
    private long ratings;
    private long comments;
    private long totalActions;
    
    public TimeSeriesDataDTO() {
    }
    
    public TimeSeriesDataDTO(String date, String label, long uploads, long ratings, long comments) {
        this.date = date;
        this.label = label;
        this.uploads = uploads;
        this.ratings = ratings;
        this.comments = comments;
        this.totalActions = uploads + ratings + comments;
    }
    
    // Getters and setters
    
    public String getDate() {
        return date;
    }
    
    public void setDate(String date) {
        this.date = date;
    }
    
    public String getLabel() {
        return label;
    }
    
    public void setLabel(String label) {
        this.label = label;
    }
    
    public long getUploads() {
        return uploads;
    }
    
    public void setUploads(long uploads) {
        this.uploads = uploads;
    }
    
    public long getRatings() {
        return ratings;
    }
    
    public void setRatings(long ratings) {
        this.ratings = ratings;
    }
    
    public long getComments() {
        return comments;
    }
    
    public void setComments(long comments) {
        this.comments = comments;
    }
    
    public long getTotalActions() {
        return totalActions;
    }
    
    public void setTotalActions(long totalActions) {
        this.totalActions = totalActions;
    }
}
