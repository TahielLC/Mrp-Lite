package unpsjb.labprog.backend.business;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import unpsjb.labprog.backend.model.Producto;
import unpsjb.labprog.backend.model.Taller;

@Service
public class TallerService {
    @Autowired
    TallerRepository repository;
    @Autowired
    private ProductoRepository productoRepo;

    public List<Taller> findAll() {
        List<Taller> result = new ArrayList<>();
        repository.findAll().forEach(e -> result.add(e));
        return result;
    }

    // public List<Taller> findTalleresParaProducto(Long productoId) {
    // return repository.findTalleresConTodosTipos(productoId);
    // }
    /**
     * Recupera todos los talleres aptos para fabricar el producto,
     * ya ordenados por código
     */
    public List<Taller> findTalleresParaProducto(Long productoId) {
        return repository
                .findTalleresConTodosTipos(productoId)
                .stream()
                .sorted(Comparator.comparing(Taller::getCodigo))
                .collect(Collectors.toList());
    }

    /**
     * Recupera solo el primer taller apto (según orden alfabético)
     */
    public Optional<Taller> findPrimerTallerParaProducto(Long productoId) {
        return findTalleresParaProducto(productoId).stream().findFirst();
    }

    public List<Taller> search(String term) {
        return repository.search("%" + term.toUpperCase() + "%");
    }

    public Page<Taller> findByPage(int page, int size) {
        return repository.findAll(PageRequest.of(page, size));
    }

    public Taller findByCode(String codigo) {
        return repository.findByCode(codigo).orElse(null);
    }

    @Transactional
    public Taller save(Taller e) {
        return repository.save(e);
    }

    public Taller findByName(String nombre) {
        return repository.findByName(nombre).orElse(null);
    }

    public Taller findById(long id) {
        return repository.findById(id).orElse(null);
    }

    /**
     * Recupera el primer taller a partir del nombre del producto.
     * 
     * @throws ProductoNotFoundException si el producto no existe.
     */
    public Taller recuperarPrimerTallerParaProducto(String nombreProducto) {
        // 1) Busco el producto o lanzo excepción
        Producto producto = productoRepo
                .findByNombre(nombreProducto.trim())
                .orElseThrow(() -> new ProductoNotFoundException("El producto no existe"));

        // 2) Recupero el primer taller
        return findPrimerTallerParaProducto(producto.getId())
                .orElse(null); // null indicará “sin talleres disponibles”
    }
}
