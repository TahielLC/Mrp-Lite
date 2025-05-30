package unpsjb.labprog.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class Tarea {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    String nombre;

    int orden;

    int tiempo;

    @ManyToOne
    private TipoEquipo tipoEquipo;

    // Constructor de copia
    public Tarea(Tarea original) {
        this.id = null; // para que JPA genere uno nuevo
        this.nombre = original.nombre;
        this.orden = original.orden;
        this.tiempo = original.tiempo;
        this.tipoEquipo = original.tipoEquipo;
    }
}
