import { Cliente } from "../clientes/cliente";

export interface PedidoFabricacion {
  id?: number;
  fecha_pedido: string; // ISO date string
  fecha_entrega: string; // ISO date string
  cantidad: number;
  cliente: Cliente | null; // si más adelante manejas cliente
  producto?: any;
  estadoPedido?: string;
  ordenesTrabajo?: any[];
}
