package unpsjb.labprog.backend.model;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class OrdenTrabajo {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    int numero;

    /** A qué pedido pertenece */
    @ManyToOne
    private PedidoFabricacion pedidoFabricacion;

    /**
     * Una orden de trabajo agrupa varias planificaciones (tareas asignadas a
     * equipos)
     */
    @OneToMany(mappedBy = "ordenTrabajo", cascade = CascadeType.ALL)
    private List<Planificacion> planificaciones;
}
