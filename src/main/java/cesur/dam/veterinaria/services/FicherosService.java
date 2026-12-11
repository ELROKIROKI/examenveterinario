package cesur.dam.veterinaria.services;

import cesur.dam.veterinaria.records.VisitaRecord;
import cesur.dam.veterinaria.records.MascotaRecord;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FicherosService {

    // Jackson 3 ya entiende LocalDate, no hace falta registrar JavaTimeModule.
    private final ObjectMapper mapper = new ObjectMapper();

    public List<MascotaRecord> leerMascotas(String ruta) {
        return mapper.readValue(new File(ruta), new TypeReference<List<MascotaRecord>>() {
        });
    }

    public int generarAgenda(List<MascotaRecord> mascotas, LocalDate fecha, String ruta) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula");
        }

        List<MascotaRecord> ordenados = new ArrayList<>(mascotas);
        ordenados.sort((a, b) -> a.nombre().compareTo(b.nombre()));

        List<String> lineas = new ArrayList<>();
        lineas.add("AGENDA DEL " + fecha);
        lineas.add("====================");

        int total = 0;
        for (MascotaRecord mascota : ordenados) {
            for (VisitaRecord visita : mascota.visitas()) {
                if (fecha.equals(visita.fecha())) {
                    lineas.add(mascota.nombre() + " - " + visita.motivo());
                    total++;
                }
            }
        }

        if (total == 0) {
            lineas.add("No hay visitas este día");
        }
        lineas.add("");
        lineas.add("Total de visitas: " + total);

        try {
            Files.write(Path.of(ruta), lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Error al escribir la agenda: " + ruta, e);
        }
        return total;
    }
}
