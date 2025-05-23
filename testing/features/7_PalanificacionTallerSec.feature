# language: es
Característica: administra planificación de pedidos de fabricación
   Planifica, replanifica pedidos planificados y nuevos generados

  Esquema del escenario: Planificación sobre un taller seleccionado de un producto
    Dado el producto "<producto>"
    Y el taller "<taller>"
    Y tomando como base de planificación la fecha "01/01/2023"
    Cuando se solicita planificar con esquema de pronta entregar
    Entonces se obtiene la <planificación> con <status> y "<respuesta>"

    Ejemplos:
      | producto        | taller | planificación | status | respuesta                                                   |
      | mesa 1.80x0.70  | este   |             1 |    200 | Producto planificado pronta entrega en taller correctamente |
      | mesa 2x1        | este   |             2 |    200 | Producto planificado pronta entrega en taller correctamente |
      | silla estándar  | este   |             0 |    200 | Producto planificado pronta entrega en taller correctamente |
      | banqueta        | este   |             0 |    200 | Producto planificado pronta entrega en taller correctamente |
      | zócalos de 1.5m | centro |             0 |    200 | Producto planificado pronta entrega en taller correctamente |
      | zócalos de 2m   | centro |             0 |    200 | Producto planificado pronta entrega en taller correctamente |
      | zócalos de 2.5m | centro |             0 |    200 | Producto planificado pronta entrega en taller correctamente |
      | puerta estándar | este   |             0 |    200 | Producto planificado pronta entrega en taller correctamente |
      | puerta doble    | este   |             0 |    200 | Producto planificado pronta entrega en taller correctamente |
      | perchero de pie | oeste  |             0 |    200 | Producto planificado pronta entrega en taller correctamente |
