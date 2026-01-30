package pt.ipleiria.estg.dei.ei.dae.academics.dtos;

import pt.ipleiria.estg.dei.ei.dae.academics.entities.Collaborator;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class AuthorDTO {
    private String username;
    private String name;

    public AuthorDTO() {
    }

    public AuthorDTO(String username, String name) {
        this.username = username;
        this.name = name;
    }

    public static AuthorDTO from(Collaborator collaborator) {
        return new AuthorDTO(
                collaborator.getUsername(),
                collaborator.getName()
        );
    }

    public static List<AuthorDTO> from(Collection<Collaborator> collaborators) {
        return collaborators.stream()
                .map(AuthorDTO::from)
                .collect(Collectors.toList());
    }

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
}
