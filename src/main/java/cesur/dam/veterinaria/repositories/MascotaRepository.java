package cesur.dam.veterinaria.repositories;

import cesur.dam.veterinaria.models.Mascota;
import org.hibernate.SessionFactory;

import java.util.Optional;

public class MascotaRepository {

    private final SessionFactory sessionFactory;

    public MascotaRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Mascota save(Mascota mascota) {
        this.sessionFactory.getCurrentSession().persist(mascota);
        return mascota;
    }

    public Optional<Mascota> findFichaCompleta(Integer id) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Mascota c LEFT JOIN FETCH c.visitas WHERE c.id = :id", Mascota.class)
                .setParameter("id", id)
                .uniqueResultOptional();
    }

    public Optional<Mascota> findById(Integer id) {
        return Optional.ofNullable(
                this.sessionFactory.getCurrentSession().find(Mascota.class, id));
    }
}
