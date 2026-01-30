package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

public class PutPublicationDTO {
    private String title;

    public PutPublicationDTO() {
    }

    public PutPublicationDTO(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
