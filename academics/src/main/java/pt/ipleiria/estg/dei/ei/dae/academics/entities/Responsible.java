package pt.ipleiria.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.Entity;

@Entity
public class Responsible extends Collaborator {
    public Responsible() {
    }

    public Responsible(String username, String password, String name, String email) {
        super(username, password, name, email);
    }


}
