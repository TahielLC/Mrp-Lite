package unpsjb.labprog.backend.business;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import unpsjb.labprog.backend.model.Taller;

public interface TallerRepository extends JpaRepository<Taller, Long> {

    @Query("SELECT e FROM Taller e WHERE UPPER(e.nombre) LIKE ?1")
    List<Taller> search(String term);

    @Query("SELECT e FROM Taller e WHERE e.codigo = ?1")
    Optional<Taller> findByCode(String codigo);

    @Query("SELECT e FROM Taller e WHERE UPPER(e.nombre) LIKE ?1")
    Optional<Taller> findByName(String nombre);

    @Query("""
              SELECT t
              FROM Taller t
              WHERE NOT EXISTS (
                SELECT te
                FROM Producto p
                JOIN p.tareas tar
                JOIN tar.tipoEquipo te
                WHERE p.id = :productoId
                  AND te NOT IN (
                    SELECT eq.tipoEquipo
                    FROM Taller t2
                    JOIN t2.equipos eq
                    WHERE t2.id = t.id
                  )
              )
              ORDER BY t.codigo
            """)
    List<Taller> findTalleresConTodosTipos(
            @Param("productoId") Long productoId);

}
