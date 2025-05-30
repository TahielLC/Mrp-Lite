package unpsjb.labprog.backend.model;

import java.time.LocalDateTime;

public class Hueco {

    private Equipo equipo;
    private LocalDateTime inicio;
    private LocalDateTime fin;

    public Hueco(Equipo equipo, LocalDateTime inicio, LocalDateTime fin) {
        this.equipo = equipo;
        this.inicio = inicio;
        this.fin = fin;
    }

    // getters y setters
    public Equipo getEquipo() {
        return equipo;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFin() {
        return fin;
    }
}
