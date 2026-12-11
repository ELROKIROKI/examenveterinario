package cesur.dam.veterinaria.services;

import cesur.dam.veterinaria.records.MascotaRecord;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.List;

public class FicherosService {

    // Jackson 3 ya entiende LocalDate, no hace falta registrar JavaTimeModule.
    private final ObjectMapper mapper = new ObjectMapper();

    public List<MascotaRecord> leerMascotas(String ruta) {
        return mapper.readValue(new File(ruta), new TypeReference<List<MascotaRecord>>() {
        });
    }
}
