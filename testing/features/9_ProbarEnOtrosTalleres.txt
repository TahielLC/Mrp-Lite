# language: es
Característica: Replanificación automática en varios talleres (pedido preexistente dinámico)
  Como integrador
  Quiero tomar cualquier pedido en estado NO_PLANIFICABLE
  Para replanificarlo vía multi‑taller sin usar un ID hard‑codeado

  Escenario: Replanificar un pedido NO_PLANIFICABLE encontrado en la API
    Dado que existe al menos un pedido con estadoPedido="NO_PLANIFICABLE"
    Y tomado el primer pedido NO_PLANIFICABLE de la lista
    Y tomando como base de planificación la fecha de entrega del pedido
    Cuando se solicita planificar multi‑taller
    Entonces la respuesta tendrá statusCode=200 y mensaje="Planificación multi-taller ejecutada correctamente"
    Y la cantidad de planificaciones devueltas debe ser mayor que 0
    Y el pedido con ID debe tener estadoPedido="PLANIFICADO" en el sistema
