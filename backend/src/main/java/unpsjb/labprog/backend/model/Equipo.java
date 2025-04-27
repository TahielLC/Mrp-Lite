package unpsjb.labprog.backend.model;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Equipo {
    String codigo;
    int capacidad;
    List<Taller> talleres;
}
