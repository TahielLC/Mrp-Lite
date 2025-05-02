package unpsjb.labprog.backend.business;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import unpsjb.labprog.backend.model.Equipo;

@Service
public class EquipoService {

    @Autowired
    EquipoRepository repository;

    public List<Equipo> findAll() {
        List<Equipo> result = new ArrayList<>();
        repository.findAll().forEach(e -> result.add(e));
        return result;
    }

    public List<Equipo> search(String term) {
        return repository.search("%" + term.toUpperCase() + "%");
    }

    public Page<Equipo> findByPage(int page, int size) {
        return repository.findAll(PageRequest.of(page, size));
    }

    public Equipo findByCode(String codigo) {
        return repository.findByCode(codigo).orElse(null);
    }

    @Transactional
    public Equipo save(Equipo e) {
        return repository.save(e);
    }

}
