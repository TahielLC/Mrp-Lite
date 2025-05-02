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
import unpsjb.labprog.backend.business.EquipoService;
import unpsjb.labprog.backend.model.Equipo;

@RestController
@RequestMapping("equipos")
public class EquipoPresenter {

    @Autowired
    EquipoService service;

    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<Object> findAll() {
        return Response.ok(service.findAll());
    }

    @RequestMapping(value = "/codigo/{codigo}", method = RequestMethod.GET)
    public ResponseEntity<Object> findByCode(@PathVariable("codigo") String codigo) {
        Equipo aEquipoOrNull = service.findByCode(codigo);
        return (aEquipoOrNull != null) ? Response.ok(aEquipoOrNull)
                : Response.notFound("Equipo con  " + codigo + " no encontrada");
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
    public ResponseEntity<Object> create(@RequestBody Equipo aEquipo) {
        if (aEquipo.getId() != null) {
            return Response.error(aEquipo, "Está intentando crear un Equipo, éste no puede tener un id definido");
        }
        return Response.ok(service.save(aEquipo), "Equipo " + aEquipo.getCodigo() + " creado correctamente");
    }

}
