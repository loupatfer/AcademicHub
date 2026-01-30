package pt.ipleiria.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.Entity;

@Entity
public class Administrator extends Responsible {
    public Administrator() {}

    public Administrator(String username, String password, String name, String email) {
        super(username, password, name, email);
    }
}
