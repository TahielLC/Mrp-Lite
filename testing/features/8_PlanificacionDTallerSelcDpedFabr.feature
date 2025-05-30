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
      | cuit       | fechaPedido  | fechaEntrega | cantidad | producto        | taller | planificación | status | respuesta                                                   |
      | 1000000001 | "2023-05-04" | "2023-05-29" |       10 | mesa 1.80x0.70  | este   |            21 |    200 | Producto planificado pronta entrega en taller correctamente |
      | 2000000002 | "2023-05-04" | "2023-05-30" |       70 | mesa 2x1        | este   |            22 |    200 | Producto planificado pronta entrega en taller correctamente |
      | 3000000003 | "2023-05-04" | "2023-05-28" |      295 | silla estándar  | este   |            23 |    200 | Producto planificado pronta entrega en taller correctamente |
      | 4000000004 | "2023-05-04" | "2023-05-31" |      230 | banqueta        | este   |            24 |    200 | Producto planificado pronta entrega en taller correctamente |
      | 5000000005 | "2023-05-04" | "2023-05-30" |      400 | zócalos de 2.5m | centro |            25 |    200 | Producto planificado pronta entrega en taller correctamente |
      | 1000000001 | "2023-05-20" | "2023-06-06" |       40 | zócalos de 2m   | centro |            10 |    200 | Producto planificado pronta entrega en taller correctamente |
      | 2000000002 | "2023-05-20" | "2023-06-06" |      123 | zócalos de 1.5m | centro |             5 |    200 | Producto planificado pronta entrega en taller correctamente |
      | 3000000003 | "2023-05-20" | "2023-06-06" |      350 | puerta estándar | este   |             5 |    200 | Producto planificado pronta entrega en taller correctamente |
      | 4000000004 | "2023-05-20" | "2023-06-06" |      200 | puerta doble    | este   |             7 |    200 | Producto planificado pronta entrega en taller correctamente |
      | 5000000005 | "2023-05-20" | "2023-06-06" |      450 | perchero de pie | oeste  |             9 |    200 | Producto planificado pronta entrega en taller correctamente |
