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

    @RequestMapping(value = "/cuit/{cuit}", method = RequestMethod.GET)
    public ResponseEntity<Object> findByCode(@PathVariable("cuil") Integer cuit) {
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
    public ResponseEntity<String> guardarCliente(@RequestBody Cliente cliente) {
        // lógica de guardado...
        String mensaje = String.format("Cliente %s (%d) registrado correctamente",
                cliente.getRazonSocial(), cliente.getCuit());
        return ResponseEntity.ok(mensaje);
    }
    // public ResponseEntity<Object> create(@RequestBody Cliente aCliente) {
    //     if (aCliente.getCuit() != 0 || aCliente.getRazonSocial() == null || aCliente.getRazonSocial().isBlank()) {
    //         return Response.ok(aCliente, "CUIT y razón social son obligatorios");
    //     }
    //     return Response.ok(service.save(aCliente));
    // }

    @RequestMapping("/{cuit}")
    public ResponseEntity<Object> delete(@PathVariable("cuit") Integer cuit) {
        Cliente existente = service.findByCode(cuit);
        if (existente == null) {
            return Response.notFound("Cliente con CUIT " + cuit + " no existe");
        }

        service.deleteByCuit(cuit);
        return Response.ok("Cliente con CUIT " + cuit + " eliminado exitosamente");
    }
}
