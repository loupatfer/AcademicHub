package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

public class PublicationConfidentialDTO {
    private Boolean confidential;

    public PublicationConfidentialDTO() {
    }

    public PublicationConfidentialDTO(Boolean confidential) {
        this.confidential = confidential;
    }

    public Boolean getConfidential() {
        return confidential;
    }

    public void setConfidential(Boolean confidential) {
        this.confidential = confidential;
    }
}
