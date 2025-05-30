package unpsjb.labprog.backend.model;

//import java.sql.Time;
import java.sql.Timestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class Planificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    Timestamp inicio;

    Timestamp fin;

    @ManyToOne
    Equipo equipo;

    @ManyToOne
    Tarea tarea;

    /** Relación al pedido de fabricación */
    // Esta es la relacion que se agrego
    @ManyToOne
    @JoinColumn(name = "pedido_fabricacion_id", nullable = true)
    private PedidoFabricacion pedido;

    /** La orden de trabajo a la que pertenece */
    @ManyToOne
    @JoinColumn(name = "orden_trabajo_id")
    private OrdenTrabajo ordenTrabajo;

}
