package cesur.dam.veterinaria.services;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateService {

    private final SessionFactory sf;

    public HibernateService() {
        this.sf = new Configuration().configure().buildSessionFactory();
    }

    public void cerrar() {
        sf.close();
    }
}
