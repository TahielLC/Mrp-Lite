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
import unpsjb.labprog.backend.business.TipoEquipoService;
import unpsjb.labprog.backend.model.TipoEquipo;

@RestController
@RequestMapping("tipoEquipo")
public class TipoEquipoPresenter {
    @Autowired
    TipoEquipoService service;

    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<Object> findAll() {
        return Response.ok(service.findAll());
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

    @RequestMapping(value = "/nombre/{nombre}", method = RequestMethod.GET)
    public ResponseEntity<Object> findByName(@PathVariable("nombre") String nombre) {
        TipoEquipo aTipoEquipoOrNull = service.findByName(nombre);
        return (aTipoEquipoOrNull != null) ? Response.ok(aTipoEquipoOrNull)
                : Response.notFound("Tipo equipo con " + nombre.trim() + " no encontrada");
    }

    @RequestMapping(method = RequestMethod.POST)
    public ResponseEntity<Object> create(@RequestBody TipoEquipo nuevo) {
        // 1) Validación de ID
        if (nuevo.getId() != 0) {
            return Response.error(
                    nuevo,
                    "Está intentando crear un Tipo de Equipo, éste no puede tener un id indefinido.");
        }

        // 2) Compruebo existencia previa
        TipoEquipo existente = service.findByName(nuevo.getNombre());
        if (existente != null) {
            // Devuelvo el existente y no persisto nada
            return Response.ok(
                    existente,
                    "Tipo de equipo \"" + existente.getNombre() + "\" ya existe");
        }

        // 3) No existía, persisto y devuelvo creado
        TipoEquipo guardado = service.save(nuevo);
        return Response.ok(
                guardado,
                "Tipo de equipo " + guardado.getNombre() + " registrado correctamente");
    }

    @RequestMapping(value = "/id/{id}", method = RequestMethod.GET)
    public ResponseEntity<Object> findById(@PathVariable("id") Integer id) {
        TipoEquipo aTipoEquipoOrNull = service.findById(id);
        return (aTipoEquipoOrNull != null) ? Response.ok(aTipoEquipoOrNull)
                : Response.notFound("Obra id " + id + " no encontrada");
    }

}
