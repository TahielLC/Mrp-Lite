package unpsjb.labprog.backend.business;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import unpsjb.labprog.backend.model.Equipo;

public interface EquipoRepository extends JpaRepository<Equipo, Integer> {

    @Query("SELECT e FROM Equipo e WHERE UPPER(e.codigo) LIKE ?1")
    List<Equipo> search(String term);

    @Query("SELECT e FROM Equipo e WHERE e.codigo = ?1")
    Optional<Equipo> findByCode(String codigo);

}
