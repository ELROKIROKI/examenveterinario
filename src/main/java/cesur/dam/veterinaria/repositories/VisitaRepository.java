package cesur.dam.veterinaria.repositories;

import cesur.dam.veterinaria.models.Visita;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class VisitaRepository {

    private final SessionFactory sessionFactory;

    public VisitaRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Optional<Visita> findById(Integer id) {
        return Optional.ofNullable(
                this.sessionFactory.getCurrentSession().find(Visita.class, id));
    }
}
