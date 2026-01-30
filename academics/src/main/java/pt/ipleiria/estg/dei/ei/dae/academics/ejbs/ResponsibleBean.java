package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Responsible;
import pt.ipleiria.estg.dei.ei.dae.academics.security.Hasher;

@Stateless
public class ResponsibleBean {
    @PersistenceContext
    private EntityManager entityManager;

    public void create(String username, String password, String name, String email) {
        Responsible responsible = new Responsible(username, Hasher.hash(password), name, email);

        entityManager.persist(responsible);
        entityManager.flush();

    }
    public void update(String username, String password, String name, String email) {

        Responsible responsible = entityManager.find(Responsible.class, username);
        responsible.setPassword(Hasher.hash(password));
        responsible.setName(name);
        responsible.setEmail(email);
        entityManager.persist(responsible);

    }
}
