package unpsjb.labprog.backend.model;

import java.util.Collection;
import java.util.Date;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
public class PedidoFabricacion {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    Date fecha_pedido;

    Date fecha_entrega;

    @Column(nullable = false)
    int cantidad;

    @ManyToOne
    Cliente clientes;

    @ManyToOne
    Producto productos;

    @Enumerated(EnumType.STRING)
    private Estado estadoPedido;

    /** Un pedido puede generar muchas órdenes de trabajo */
    @OneToMany(mappedBy = "pedidoFabricacion", cascade = CascadeType.ALL)
    private Collection<OrdenTrabajo> ordenesTrabajo;
}
