package cesur.dam.veterinaria;

import cesur.dam.veterinaria.records.MascotaRecord;
import cesur.dam.veterinaria.services.FicherosService;
import cesur.dam.veterinaria.services.HibernateService;
import cesur.dam.veterinaria.services.JdbcService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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

        hibernateService.cerrar();
    }
}
