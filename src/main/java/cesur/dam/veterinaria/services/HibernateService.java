package cesur.dam.veterinaria.services;

import cesur.dam.veterinaria.models.Mascota;
import cesur.dam.veterinaria.models.Visita;
import cesur.dam.veterinaria.repositories.MascotaRepository;
import cesur.dam.veterinaria.repositories.VisitaRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class HibernateService {

    private final SessionFactory sf;
    private final MascotaRepository mascotaRepository;
    private final VisitaRepository visitaRepository;

    public HibernateService() {
        this.sf = new Configuration().configure().buildSessionFactory();
        this.mascotaRepository = new MascotaRepository(sf);
        this.visitaRepository = new VisitaRepository(sf);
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

    public Optional<Mascota> buscarFichaCompleta(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("El id no puede ser nulo");
        }

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Optional<Mascota> ficha = mascotaRepository.findFichaCompleta(id);
            tx.commit();
            return ficha;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public boolean moverVisita(Integer idVisita, Integer idMascotaDestino) {
        if (idVisita == null || idMascotaDestino == null) {
            throw new IllegalArgumentException("El id de la visita y el del mascota destino son obligatorios");
        }

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Optional<Visita> visita = visitaRepository.findById(idVisita);
            Optional<Mascota> destino = mascotaRepository.findById(idMascotaDestino);

            boolean movida = false;
            if (visita.isPresent() && destino.isPresent()) {
                Mascota origen = visita.get().getMascota();
                origen.removeVisita(visita.get());
                destino.get().addVisita(visita.get());
                movida = true;
            }

            tx.commit();
            return movida;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public List<Visita> visitasCaras(BigDecimal importeMinimo) {
        if (importeMinimo == null) {
            throw new IllegalArgumentException("El importe mínimo no puede ser nulo");
        }

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Visita> visitas = visitaRepository.findVisitasCaras(importeMinimo);
            tx.commit();
            return visitas;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }
}
