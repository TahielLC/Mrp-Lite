package unpsjb.labprog.backend.business;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import unpsjb.labprog.backend.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    @Query("SELECT e FROM Producto e WHERE UPPER(e.nombre) LIKE ?1")
    List<Producto> search(String term);

    @Query("SELECT e FROM Producto e WHERE UPPER(e.nombre) = UPPER(?1)")
    Optional<Producto> findByNombre(String nombre);

}
