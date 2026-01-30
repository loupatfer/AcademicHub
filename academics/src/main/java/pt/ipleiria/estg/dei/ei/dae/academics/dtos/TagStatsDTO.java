package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

/**
 * DTO representing tag statistics for leaderboards.
 * Shows tag popularity metrics.
 */
public class TagStatsDTO {
    
    private long id;
    private String name;
    private String scientificArea;
    private long publicationCount;
    private long subscriberCount;
    
    public TagStatsDTO() {
    }
    
    public TagStatsDTO(long id, String name, String scientificArea, 
                       long publicationCount, long subscriberCount) {
        this.id = id;
        this.name = name;
        this.scientificArea = scientificArea;
        this.publicationCount = publicationCount;
        this.subscriberCount = subscriberCount;
    }
    
    // Getters and setters
    
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getScientificArea() {
        return scientificArea;
    }
    
    public void setScientificArea(String scientificArea) {
        this.scientificArea = scientificArea;
    }
    
    public long getPublicationCount() {
        return publicationCount;
    }
    
    public void setPublicationCount(long publicationCount) {
        this.publicationCount = publicationCount;
    }
    
    public long getSubscriberCount() {
        return subscriberCount;
    }
    
    public void setSubscriberCount(long subscriberCount) {
        this.subscriberCount = subscriberCount;
    }
}
