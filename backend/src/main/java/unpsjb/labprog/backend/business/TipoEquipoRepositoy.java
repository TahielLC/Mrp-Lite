package unpsjb.labprog.backend.business;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import unpsjb.labprog.backend.model.TipoEquipo;

public interface TipoEquipoRepositoy extends JpaRepository<TipoEquipo, Integer> {

    @Query("SELECT e FROM TipoEquipo e WHERE UPPER(e.nombre) LIKE ?1")
    List<TipoEquipo> search(String term);

    @Query("SELECT e FROM TipoEquipo e WHERE UPPER(e.nombre) = UPPER(?1)")
    Optional<TipoEquipo> findByName(String nombre);

}
