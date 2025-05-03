package unpsjb.labprog.backend.model;

import java.util.Date;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class PedidoFabricacion {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    Date fecha_pedido;

    Date fecha_entrega;

    int cantidad;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "pedidoFabricacion_id")
    private OrdenTrabajo ordenTrabajo;

    @ManyToOne
    List<Cliente> clientes;

    @ManyToOne
    List<Producto> productos;

    @Enumerated(EnumType.STRING)
    private Estado estadoPedido;
}
