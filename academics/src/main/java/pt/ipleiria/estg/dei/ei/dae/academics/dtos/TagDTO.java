package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

import pt.ipleiria.estg.dei.ei.dae.academics.entities.ScientificArea;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Tag;


import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class TagDTO implements Serializable {

    private String name;
    private long id;
    private String scientificArea;


    // Default constructor (required by JPA)

    public TagDTO() {

    }

    public TagDTO(long id, String name, String scientificArea) {
        this.id = id;
        this.name = name;
        this.scientificArea = scientificArea;
    }




    // Getters and Setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getScientificArea() {
        return scientificArea;
    }

    public void setScientificArea(String scientificArea) {
        this.scientificArea = scientificArea;
    }

    public static TagDTO from(Tag tag) {
        return new TagDTO(
                tag.getId(),
                tag.getName(),
                tag.getScientificArea() != null ? tag.getScientificArea().getDisplayName() : ScientificArea.OUTRO.getDisplayName()
        );
    }
    // converts an entire collection of entities into a list of DTOs
    public static List<TagDTO> from(Collection<Tag> tags) {
        return tags.stream().map(TagDTO::from).collect(Collectors.toList());
    }
}
