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
}
