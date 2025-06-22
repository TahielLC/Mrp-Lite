package unpsjb.labprog.backend.presenter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import unpsjb.labprog.backend.Response;
import unpsjb.labprog.backend.business.ClienteService;
import unpsjb.labprog.backend.model.Cliente;

@RestController
@RequestMapping("cliente")
public class ClientePresenter {

    @Autowired
    ClienteService service;

    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<Object> findAll() {
        return Response.ok(service.findAll());
    }

    /**
     * Nuevo endpoint para obtener por ID, usando la misma nomenclatura.
     */
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ResponseEntity<Object> findById(@PathVariable("id") Long id) {
        Cliente cliente = service.findById(id);
        return (cliente != null)
                ? Response.ok(cliente, "Cliente encontrado")
                : Response.notFound("Cliente con id " + id + " no encontrado");
    }

    @RequestMapping(value = "/cuit/{cuit}", method = RequestMethod.GET)
    public ResponseEntity<Object> findByCode(@PathVariable("cuit") Long cuit) {
        Cliente aPlayOrNull = service.findByCode(cuit);
        return (aPlayOrNull != null) ? Response.ok(aPlayOrNull)
                : Response.notFound("Cliente con  " + cuit + " no encontrada");
    }

    @RequestMapping(value = "/page", method = RequestMethod.GET)
    public ResponseEntity<Object> findByPage(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Response.ok(service.findByPage(page, size));
    }

    @RequestMapping(value = "/search/{term}", method = RequestMethod.GET)
    public ResponseEntity<Object> search(@PathVariable("term") String term) {
        return Response.ok(service.search(term));
    }

    @RequestMapping(method = RequestMethod.POST)
    public ResponseEntity<Object> create(@RequestBody Cliente aCliente) {
        // Si no viene razonSocial, lo igualamos a nombre
        if (aCliente.getRazonSocial() == null || aCliente.getRazonSocial().isBlank()) {
            aCliente.setRazonSocial(aCliente.getNombre());
        }
        return (aCliente.getId() != 0)
                ? Response.notFound("Esta intentando crear un cliente. Esta no puede tener un id indefinido.")
                : Response.ok(service.save(aCliente),
                        "Cliente " + aCliente.getNombre() + " (" + aCliente.getCuit() + ") registrado correctamente");
    }

    @RequestMapping("/{cuit}")
    public ResponseEntity<Object> delete(@PathVariable("cuit") Long cuit) {
        Cliente existente = service.findByCode(cuit);
        if (existente == null) {
            return Response.notFound("Cliente con CUIT " + cuit + " no existe");
        }

        service.deleteByCuit(cuit);
        return Response.ok("Cliente con CUIT " + cuit + " eliminado exitosamente");
    }
}
