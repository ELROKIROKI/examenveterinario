package cesur.dam.veterinaria;

import cesur.dam.veterinaria.records.MascotaRecord;
import cesur.dam.veterinaria.services.FicherosService;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        FicherosService ficherosService = new FicherosService();

        System.out.println("---- H1 leerMascotas ----");
        List<MascotaRecord> mascotas = ficherosService.leerMascotas("mascotas.json");
        System.out.println("Mascotas leídos: " + mascotas.size());
        for (MascotaRecord mascota : mascotas) {
            System.out.println(mascota.nombre() + " (" + mascota.visitas().size() + " visitas)");
        }
    }
}
