package cesur.dam.veterinaria;

import cesur.dam.veterinaria.models.Mascota;
import cesur.dam.veterinaria.models.Visita;
import cesur.dam.veterinaria.records.MascotaRecord;
import cesur.dam.veterinaria.services.FicherosService;
import cesur.dam.veterinaria.services.HibernateService;
import cesur.dam.veterinaria.services.JdbcService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Main {

    public static void main(String[] args) {
        FicherosService ficherosService = new FicherosService();
        JdbcService jdbcService = new JdbcService();
        HibernateService hibernateService = new HibernateService();

        System.out.println("---- H1 leerMascotas ----");
        List<MascotaRecord> mascotas = ficherosService.leerMascotas("mascotas.json");
        System.out.println("Mascotas leídos: " + mascotas.size());
        for (MascotaRecord mascota : mascotas) {
            System.out.println(mascota.nombre() + " (" + mascota.visitas().size() + " visitas)");
        }

        System.out.println("---- H2 generarAgenda ----");
        int visitasDia = ficherosService.generarAgenda(mascotas, LocalDate.of(2025, 1, 20), "agenda_2025-01-20.txt");
        System.out.println("Visitas en la agenda del 2025-01-20: " + visitasDia);
        int visitasVacio = ficherosService.generarAgenda(mascotas, LocalDate.of(2025, 1, 10), "agenda_2025-01-10.txt");
        System.out.println("Visitas en la agenda del 2025-01-10: " + visitasVacio);

        System.out.println("---- Conexión JDBC ----");
        System.out.println("Conexión correcta: " + jdbcService.probarConexion());

        System.out.println("---- H3 importarMascotas ----");
        System.out.println("Mascotas importados (1ª vez): " + jdbcService.importarMascotas(mascotas));
        System.out.println("Mascotas importados (2ª vez): " + jdbcService.importarMascotas(mascotas));

        System.out.println("---- H4 registrarVisita ----");
        boolean registrada = jdbcService.registrarVisita(2, LocalDate.of(2026, 12, 1), "Revisión", new BigDecimal("50.00"));
        System.out.println("Visita registrada para el mascota 2: " + registrada);
        boolean noRegistrada = jdbcService.registrarVisita(999, LocalDate.of(2026, 12, 1), "Revisión", new BigDecimal("50.00"));
        System.out.println("Visita registrada para el mascota 999: " + noRegistrada);

        System.out.println("---- H5 facturacionPorMascota ----");
        Map<Integer, BigDecimal> facturacion = jdbcService.facturacionPorMascota();
        for (Integer id : facturacion.keySet()) {
            System.out.println("Mascota " + id + ": " + facturacion.get(id));
        }

        System.out.println("---- Hibernate ----");
        System.out.println("Hibernate configurado correctamente");

        System.out.println("---- H6 guardarMascotaConVisitas ----");
        Mascota nuevo = new Mascota();
        nuevo.setNombre("Rocky");
        nuevo.setEspecie("Perro");
        nuevo.setFechaNacimiento(LocalDate.of(2022, 5, 10));
        nuevo.setNombreDueno("Pablo Ruiz");
        nuevo.setUltimaVisita(LocalDate.of(2026, 12, 2));
        nuevo.setTelefonoDueno("611000111");

        Visita visita1 = new Visita();
        visita1.setFecha(LocalDate.of(2026, 11, 3));
        visita1.setMotivo("Vacunación");
        visita1.setImporte(new BigDecimal("60.00"));
        nuevo.addVisita(visita1);

        Visita visita2 = new Visita();
        visita2.setFecha(LocalDate.of(2026, 12, 2));
        visita2.setMotivo("Revisión");
        visita2.setImporte(new BigDecimal("25.00"));
        nuevo.addVisita(visita2);

        Mascota guardado = hibernateService.guardarMascotaConVisitas(nuevo);
        System.out.println("Mascota guardado: " + guardado);

        System.out.println("---- H7 buscarFichaCompleta ----");
        Optional<Mascota> ficha = hibernateService.buscarFichaCompleta(guardado.getId());
        if (ficha.isPresent()) {
            System.out.println(ficha.get());
            for (Visita visita : ficha.get().getVisitas()) {
                System.out.println("  " + visita);
            }
        }
        System.out.println("¿Existe el mascota 9999?: " + hibernateService.buscarFichaCompleta(9999).isPresent());

        System.out.println("---- H8 moverVisita ----");
        Integer idVisita = guardado.getVisitas().get(0).getId();
        System.out.println("Visita " + idVisita + " movida al mascota 1: " + hibernateService.moverVisita(idVisita, 1));
        System.out.println("Visita 9999 movida al mascota 1: " + hibernateService.moverVisita(9999, 1));
        Optional<Mascota> destino = hibernateService.buscarFichaCompleta(1);
        if (destino.isPresent()) {
            System.out.println(destino.get());
            for (Visita visita : destino.get().getVisitas()) {
                System.out.println("  " + visita);
            }
        }

        System.out.println("---- H9 visitasCaras ----");
        List<Visita> caras = hibernateService.visitasCaras(new BigDecimal("30"));
        for (Visita visita : caras) {
            System.out.println(visita.getFecha() + " | " + visita.getMotivo() + " | " + visita.getImporte()
                    + " | " + visita.getMascota().getNombre() + " | " + visita.getMascota().getNombreDueno());
        }

        hibernateService.cerrar();
    }
}
