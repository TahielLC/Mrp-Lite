package unpsjb.labprog.backend.business;

import java.time.LocalDateTime;
import java.util.ArrayList;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import unpsjb.labprog.backend.model.Equipo;
import unpsjb.labprog.backend.model.Hueco;
import unpsjb.labprog.backend.model.Planificacion;

public class HuecoManager {
    private static HuecoManager instancia;
    private Map<Long, List<Hueco>> cacheHuecos = new HashMap<>();

    private HuecoManager() {
    }

    public static synchronized HuecoManager getInstance() {
        if (instancia == null) {
            instancia = new HuecoManager();
        }
        return instancia;
    }

    /**
     * Calcula y devuelve los huecos libres de cada equipo en el taller.
     *
     * @param equipos lista de equipos del taller.
     * @param hoy     fecha/hora de inicio ("now" o fechaBase del pedido)
     * @return Mapa equipoId -> lista de Hueco
     */
    public Map<Long, List<Hueco>> calcularHuecosEquipos(
            List<Equipo> equipos, LocalDateTime hoy) {

        Map<Long, List<Hueco>> huecosPorEquipo = new HashMap<>();

        for (Equipo e : equipos) {
            // 1) Obtener TODAS las planificaciones del equipo, ordenadas por inicio:
            List<Planificacion> planis = e.getPlanificaciones()
                    .stream()
                    .sorted(Comparator.comparing(Planificacion::getInicio))
                    .collect(Collectors.toList());

            List<Hueco> huecos = new ArrayList<>();
            // En lugar de “cursor = hoy”, arrancamos en la fecha mínima entre
            // “hoy” y el inicio de la primera planificación:
            LocalDateTime cursor = hoy;
            if (!planis.isEmpty()) {
                LocalDateTime primeraInicio = planis.get(0).getInicio().toLocalDateTime();
                // Si alguna planificación ya empezó antes de “hoy”, arranca desde esa fecha,
                // porque ahí podría haber huecos libres antes de “hoy” que se aprovecharían:
                if (primeraInicio.isBefore(cursor)) {
                    cursor = primeraInicio;
                }
            }

            // 2) Recorremos cada planificación como antes, “creando huecos” entre cursor y
            // pInicio
            for (Planificacion p : planis) {
                LocalDateTime pInicio = p.getInicio().toLocalDateTime();
                LocalDateTime pFin = p.getFin().toLocalDateTime();

                if (pInicio.isAfter(cursor)) {
                    huecos.add(new Hueco(e, cursor, pInicio));
                }
                if (pFin.isAfter(cursor)) {
                    cursor = pFin;
                }
            }

            // 3) Después de iterar todas las planificaciones, queda un hueco hasta infinito
            huecos.add(new Hueco(e, cursor, LocalDateTime.MAX));
            huecosPorEquipo.put(e.getId(), huecos);
        }

        // Actualizar cache si lo necesitas
        cacheHuecos.clear();
        cacheHuecos.putAll(huecosPorEquipo);
        return huecosPorEquipo;
    }

}
