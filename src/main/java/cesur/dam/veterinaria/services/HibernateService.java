package cesur.dam.veterinaria.services;

import cesur.dam.veterinaria.models.Mascota;
import cesur.dam.veterinaria.repositories.MascotaRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class HibernateService {

    private final SessionFactory sf;
    private final MascotaRepository mascotaRepository;

    public HibernateService() {
        this.sf = new Configuration().configure().buildSessionFactory();
        this.mascotaRepository = new MascotaRepository(sf);
    }

    public void cerrar() {
        sf.close();
    }

    public Mascota guardarMascotaConVisitas(Mascota mascota) {
        if (mascota == null) {
            throw new IllegalArgumentException("El mascota no puede ser nulo");
        }
        if (mascota.getNombre() == null || mascota.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (mascota.getNombreDueno() == null || mascota.getNombreDueno().isBlank()) {
            throw new IllegalArgumentException("El nombre del dueño no puede estar vacío");
        }

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Mascota guardado = mascotaRepository.save(mascota);
            tx.commit();
            return guardado;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }
}
