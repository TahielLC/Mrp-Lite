import { Cliente } from "../clientes/cliente";
import { Producto } from "../productos/producto";

export interface PedidoFabricacion {
  id?: number;
  fecha_pedido: string; // ISO date string
  fecha_entrega: string; // ISO date string
  cantidad: number;
  clientes: Cliente | null; // si más adelante manejas cliente
  productos: Producto | null;
  estadoPedido?: string;
  ordenesTrabajo?: any[];
}
