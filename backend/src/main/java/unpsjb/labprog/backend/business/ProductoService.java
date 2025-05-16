package unpsjb.labprog.backend.business;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import unpsjb.labprog.backend.model.Producto;

@Service
public class ProductoService {

    @Autowired
    ProductoRepository repository;

    public List<Producto> findAll() {
        List<Producto> result = new ArrayList<>();
        repository.findAll().forEach(e -> result.add(e));
        return result;
    }

    public List<Producto> search(String term) {
        return repository.search("%" + term.toUpperCase() + "%");
    }

    public Page<Producto> findByPage(int page, int size) {
        return repository.findAll(PageRequest.of(page, size));
    }

    public Producto findByNombrepProducto(String nombre) {
        return repository.findByNombre(nombre.trim())
                .orElseThrow(() -> new ProductoNotFoundException("El producto no existe"));

    }

    @Transactional
    public Producto save(Producto e) {
        return repository.save(e);
    }

}
