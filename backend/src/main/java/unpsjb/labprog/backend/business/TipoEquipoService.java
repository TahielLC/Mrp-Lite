package unpsjb.labprog.backend.business;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import unpsjb.labprog.backend.model.TipoEquipo;

@Service
public class TipoEquipoService {

    @Autowired
    TipoEquipoRepositoy repository;

    public List<TipoEquipo> findAll() {
        List<TipoEquipo> result = new ArrayList<>();
        repository.findAll().forEach(e -> result.add(e));
        return result;
    }

    public List<TipoEquipo> search(String term) {
        return repository.search("%" + term.toUpperCase() + "%");
    }

    public Page<TipoEquipo> findByPage(int page, int size) {
        return repository.findAll(PageRequest.of(page, size));
    }

    @Transactional
    public TipoEquipo save(TipoEquipo e) {
        return repository.save(e);
    }

    public TipoEquipo findByName(String nombre) {
        return repository.findByName(nombre.trim()).orElse(null);
    }

    public TipoEquipo findById(Integer id) {
        return repository.findById(id).orElse(null);
    }

}
