package unpsjb.labprog.backend.business;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import unpsjb.labprog.backend.model.Tarea;

public interface TareaRepository extends JpaRepository<Tarea, Integer> {

    @Query("SELECT e FROM Tarea e WHERE UPPER(e.nombre) LIKE ?1")
    List<Tarea> search(String term);

    @Query("SELECT e FROM Tarea e WHERE UPPER(e.nombre) = UPPER(?1)")
    Optional<Tarea> findByNombre(String nombre);

}
