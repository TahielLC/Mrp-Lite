# language: es
Característica: administra planificación de pedidos de fabricación
   Planifica, replanifica pedidos planificados y nuevos generados

  Esquema del escenario: Planificación sobre un taller seleccionado de un pedido PE
    Dado el pedido con <cuit> <fechaPedido> <fechaEntrega> "<producto>" <cantidad>
    Y el "<taller>" nombre
    Y tomando como base de planificación la fecha <fechaEntrega> del pedido
    Cuando se solicita planificar con esquema de pronta entrega
    Entonces se obtiene la <planificación> con <status> y "<respuesta>"

    Ejemplos:
      | cuit       | fechaPedido  | fechaEntrega | cantidad | producto       | taller | planificación | status | respuesta                                                   |
      | 1000000001 | "2023-05-04" | "2023-05-29" |        2 | mesa 1.80x0.70 | este   |            21 |    200 | Producto planificado pronta entrega en taller correctamente |
      | 2000000002 | "2023-05-04" | "2023-05-30" |        2 | mesa 2x1       | este   |            22 |    200 | Producto planificado pronta entrega en taller correctamente |

  Esquema del escenario: Planificación sobre un taller seleccionado de un pedido EDF
    Dado el pedido con <cuit> <fechaPedido> <fechaEntrega> "<producto>" <cantidad>
    Y el "<taller>" nombre EDF
    Y tomando como base de planificación la fecha <fechaEntrega> del pedido EDF
    Cuando se solicita planificar con entrega tardía EDF
    Entonces se obtiene la <planificación> con <status> y "<respuesta>"

    Ejemplos:
      | cuit       | fechaPedido  | fechaEntrega | cantidad | producto       | taller | planificación | status | respuesta                                         |
      | 1000000001 | "2023-05-04" | "2023-05-29" |        2 | mesa 1.80x0.70 | este   |            31 |    200 | Producto planificado entrega tardía correctamente |
      | 2000000002 | "2023-05-04" | "2023-05-30" |        2 | mesa 2x1       | este   |            32 |    200 | Producto planificado entrega tardía correctamente |
