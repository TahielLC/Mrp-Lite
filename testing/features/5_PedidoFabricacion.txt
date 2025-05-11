# language: es
Característica: administrar pedidos de fabricación
   permite generar, recuperar y gestionar los pedidos de fabricación

  Esquema del escenario: Generar nuevos pedidos de fabricación
    Dada que existe el "<Producto>"
    Y el cliente con <cuit>
    Cuando se solicita generar un pedido al cliente <cuit> con fecha de pedido <fechaPedido> para entregar en la fecha <fechaEntrega> la cantidad de <cantidad> del producto "<Producto>"
    Entonces se obtiene el siguiente <status> con la "<respuesta>" para pedido

    Ejemplos:
      | cuit       | fechaPedido  | fechaEntrega | cantidad | Producto        | status | respuesta                                    |
      | 1000000001 | "2023-05-04" | "2023-05-29" |       10 | mesa 1.80x0.70  |    200 | Pedido de fabricación generado correctamente |
      | 1000000001 | "2023-05-04" | "2023-05-29" |       20 | mesa 2x1        |    200 | Pedido de fabricación generado correctamente |
      | 1000000001 | "2023-05-04" | "2023-05-29" |       25 | silla estándar  |    200 | Pedido de fabricación generado correctamente |
      | 1000000001 | "2023-05-04" | "2023-05-29" |       30 | banqueta        |    200 | Pedido de fabricación generado correctamente |
      | 1000000001 | "2023-05-04" | "2023-05-29" |       23 | zocalos de 1.5m |    200 | Pedido de fabricación generado correctamente |
      | 1000000001 | "2023-05-04" | "2023-05-29" |       40 | zocalos de 2m   |    200 | Pedido de fabricación generado correctamente |
      | 2000000002 | "2023-05-04" | "2023-05-30" |       50 | mesa 1.80x0.70  |    200 | Pedido de fabricación generado correctamente |
      | 2000000002 | "2023-05-04" | "2023-05-30" |       70 | mesa 2x1        |    200 | Pedido de fabricación generado correctamente |
