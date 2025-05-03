package unpsjb.labprog.backend.business;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import unpsjb.labprog.backend.model.Tarea;

@Service
public class TareaService {

    @Autowired
    TareaRepository repository;

    public List<Tarea> findAll() {
        List<Tarea> result = new ArrayList<>();
        repository.findAll().forEach(e -> result.add(e));
        return result;
    }

    public List<Tarea> search(String term) {
        return repository.search("%" + term.toUpperCase() + "%");
    }

    public Page<Tarea> findByPage(int page, int size) {
        return repository.findAll(PageRequest.of(page, size));
    }

    public Tarea findBynomTarea(String nombre) {
        return repository.findByNombre(nombre).orElse(null);
    }

    @Transactional
    public Tarea save(Tarea e) {
        return repository.save(e);
    }

}
