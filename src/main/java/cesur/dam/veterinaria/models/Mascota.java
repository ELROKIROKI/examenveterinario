package cesur.dam.veterinaria.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// @Getter y @Setter en lugar de @Data: @Data genera hashCode con la lista de visitas y entra en bucle con Visita.
@Getter
@Setter
@Entity
@Table(name = "mascota")
public class Mascota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "especie", nullable = false)
    private String especie;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "nombre_dueno", nullable = false)
    private String nombreDueno;

    @Column(name = "telefono_dueno")
    private String telefonoDueno;

    @Column(name = "ultima_visita")
    private LocalDate ultimaVisita;

    @OneToMany(mappedBy = "mascota",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY)
    private List<Visita> visitas = new ArrayList<>();

    public void addVisita(Visita visita) {
        visita.setMascota(this);
        this.visitas.add(visita);
    }

    public void removeVisita(Visita visita) {
        this.visitas.remove(visita);
        visita.setMascota(null);
    }

    @Override
    public String toString() {
        return "Mascota{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", especie='" + especie + '\'' +
                ", nombreDueno='" + nombreDueno + '\'' +
                ", ultimaVisita=" + ultimaVisita +
                '}';
    }
}
