package unpsjb.labprog.backend.business;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import unpsjb.labprog.backend.model.Taller;

public interface TallerRepository extends JpaRepository<Taller, Integer> {

    @Query("SELECT e FROM Taller e WHERE UPPER(e.nombre) LIKE ?1")
    List<Taller> search(String term);

    @Query("SELECT e FROM Taller e WHERE e.codigo = ?1")
    Optional<Taller> findByCode(String codigo);

    @Query("SELECT e FROM Taller e WHERE UPPER(e.nombre) LIKE ?1")
    Optional<Taller> findByName(String nombre);

}
