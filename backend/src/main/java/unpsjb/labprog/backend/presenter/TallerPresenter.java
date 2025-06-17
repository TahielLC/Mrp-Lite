package unpsjb.labprog.backend.presenter;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import unpsjb.labprog.backend.Response;
import unpsjb.labprog.backend.business.ProductoNotFoundException;
import unpsjb.labprog.backend.business.TallerService;
import unpsjb.labprog.backend.model.Taller;

@RestController
@RequestMapping("talleres")
public class TallerPresenter {

    @Autowired
    TallerService service;

    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<Object> findAll() {
        return Response.ok(service.findAll());
    }

    @RequestMapping(value = "/id/{id}", method = RequestMethod.GET)
    public ResponseEntity<Object> findByCode(@PathVariable("id") Long id) {
        Taller aTallerOrNull = service.findById(id);
        return (aTallerOrNull != null) ? Response.ok(aTallerOrNull)
                : Response.notFound("Taller con id  " + id + " no encontrado");
    }

    @RequestMapping(value = "/codigo/{codigo}", method = RequestMethod.GET)
    public ResponseEntity<Object> findByCode(@PathVariable("codigo") String codigo) {
        Taller aTallerOrNull = service.findByCode(codigo);
        return (aTallerOrNull != null) ? Response.ok(aTallerOrNull)
                : Response.notFound("Taller con  " + codigo + " no encontrado");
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
    public ResponseEntity<Object> create(@RequestBody Taller aTaller) {
        if (aTaller.getId() != null) {
            return Response.error(aTaller,
                    "Está intentando crear un Taller, éste no puede tener un id definido.");
        }
        // 2) Compruebo existencia previa
        Taller existente = service.findByName(aTaller.getNombre());
        if (existente != null) {
            // Devuelvo el existente y no persisto nada
            return Response.ok(
                    existente,
                    "Tipo de equipo \"" + existente.getNombre() + "\" ya existe");
        }

        Taller guardado = service.save(aTaller);
        return Response.ok("Taller " + guardado.getCodigo() + " ingresado correctamente");
    }

    @RequestMapping(method = RequestMethod.PUT)
    public ResponseEntity<Object> update(@RequestBody Taller aTaller) {
        if (aTaller.getId() <= 0) {
            return Response.error(aTaller, "debe especificar un id válido para poder modificar el Taller");
        }
        return Response.ok(service.save(aTaller), "Taller " + aTaller.getCodigo() + " actualizado correctamente");
    }

    // 2) Solo el primero
    @RequestMapping(value = "/planificacion/producto/{productoId}/primero", method = RequestMethod.GET)
    public ResponseEntity<Object> getPrimerTallerParaProducto(@PathVariable Long productoId) {
        Optional<Taller> opt = service.findPrimerTallerParaProducto(productoId);
        if (opt.isEmpty()) {
            return Response.error(null, "No hay talleres disponibles para ese producto");
        }
        return Response.ok(opt.get(), "Taller recuperado exitosamente");
    }

    @RequestMapping(value = "/planificacion/producto/{productoId}", method = RequestMethod.GET)
    public ResponseEntity<Object> getTalleresParaProducto(@PathVariable Long productoId) {
        List<Taller> lista = service.findTalleresParaProducto(productoId);
        return Response.ok(lista, "Talleres recuperados exitosamente");
    }

    @RequestMapping(value = "/planificacion/porNombre/{nombre}", method = RequestMethod.GET)
    public ResponseEntity<Object> recuperarTallerPorNombre(@PathVariable("nombre") String nombre) {
        Taller taller;
        try {
            taller = service.recuperarPrimerTallerParaProducto(nombre);
        } catch (ProductoNotFoundException ex) {
            return Response.notImplemented(ex.getMessage());
        }

        return (taller != null)
                ? Response.ok(taller, "Taller recuperado exitosamente")
                : Response.notFound("No hay talleres disponibles para ese producto");
    }

}
