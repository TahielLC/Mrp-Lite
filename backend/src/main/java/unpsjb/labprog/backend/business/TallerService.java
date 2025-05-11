package unpsjb.labprog.backend.business;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import unpsjb.labprog.backend.model.Taller;

@Service
public class TallerService {
    @Autowired
    TallerRepository repository;

    public List<Taller> findAll() {
        List<Taller> result = new ArrayList<>();
        repository.findAll().forEach(e -> result.add(e));
        return result;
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

}
