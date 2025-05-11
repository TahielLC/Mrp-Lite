package unpsjb.labprog.backend.business;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import unpsjb.labprog.backend.model.Cliente;

@Service
public class ClienteService {

    @Autowired
    ClienteRepository repository;

    public List<Cliente> findAll() {
        List<Cliente> result = new ArrayList<>();
        repository.findAll().forEach(e -> result.add(e));
        return result;
    }

    public Cliente findById(int id) {
        return repository.findById(id).orElse(null);
    }

    public Cliente findByCode(Integer cuit) {
        return repository.findByCode(cuit).orElse(null);
    }

    public Page<Cliente> findByPage(int page, int size) {
        return repository.findAll(PageRequest.of(page, size));
    }

    public List<Cliente> search(String term) {
        // Preparamos el patrón con %
        String pattern = "%" + term + "%";
        // Y para el rawTerm no hacemos upper ni wildcard
        String rawTerm = "%" + term + "%";
        return repository.searchByTerm(pattern, rawTerm);
    }

    @Transactional
    public Cliente save(Cliente e) {
        return repository.save(e);
    }

    @Transactional
    public void deleteByCuit(Integer cuit) {
        repository.deleteById(cuit);
    }

}
