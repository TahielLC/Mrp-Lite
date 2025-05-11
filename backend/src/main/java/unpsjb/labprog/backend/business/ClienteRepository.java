package unpsjb.labprog.backend.business;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import unpsjb.labprog.backend.model.Cliente;

@Repository
public interface ClienteRepository
                extends CrudRepository<Cliente, Integer>, PagingAndSortingRepository<Cliente, Integer> {

        @Query("SELECT e FROM Cliente e WHERE e.cuit = ?1")
        Optional<Cliente> findByCode(Integer cuit);

        @Query("SELECT e FROM Cliente e WHERE UPPER(e.razonSocial) LIKE ?1")
        List<Cliente> search(String term);

        @Query("""
                          SELECT c
                          FROM Cliente c
                          WHERE UPPER(c.nombre) LIKE UPPER(:term)
                             OR UPPER(c.razonSocial) LIKE UPPER(:term)
                             OR str(c.cuit) LIKE :rawTerm
                        """)
        List<Cliente> searchByTerm(
                        @Param("term") String term,
                        @Param("rawTerm") String rawTerm);
}
