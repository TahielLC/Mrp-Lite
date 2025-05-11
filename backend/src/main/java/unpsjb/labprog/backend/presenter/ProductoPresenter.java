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
import unpsjb.labprog.backend.business.ProductoService;
import unpsjb.labprog.backend.model.Producto;

@RestController
@RequestMapping("productos")
public class ProductoPresenter {

    @Autowired
    ProductoService service;

    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<Object> findAll() {
        return Response.ok(service.findAll());
    }

    @RequestMapping(value = "/page", method = RequestMethod.GET)
    public ResponseEntity<Object> findByPage(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Response.ok(service.findByPage(page, size));
    }

    @RequestMapping(value = "/nombre/{nombre}", method = RequestMethod.GET)
    public ResponseEntity<Object> findByCode(@PathVariable("nombre") String nombre) {
        Producto aProductoOrNull = service.findByNombrepProducto(nombre);
        return (aProductoOrNull != null) ? Response.ok(aProductoOrNull)
                : Response.notFound("Producto con  " + nombre + " no encontrada");
    }

    @RequestMapping(value = "/search/{term}", method = RequestMethod.GET)
    public ResponseEntity<Object> search(@PathVariable("term") String term) {
        return Response.ok(service.search(term));
    }

    @RequestMapping(method = RequestMethod.POST)
    public ResponseEntity<Object> create(@RequestBody Producto aProducto) {
        if (aProducto.getId() != null) {
            return Response.error(aProducto,
                    "Está intentando crear un Producto, éste no puede tener un id definido.");
        }
        Producto guardado = service.save(aProducto);
        return Response.ok(aProducto, "Producto " + guardado.getNombre() + " ingresado correctamente");
    }

    @RequestMapping(method = RequestMethod.PUT)
    public ResponseEntity<Object> update(@RequestBody Producto aProducto) {
        if (aProducto.getId() <= 0) {
            return Response.error(aProducto, "debe especificar un id válido para poder modificar el Producto");
        }
        return Response.ok(service.save(aProducto), "Producto " + aProducto.getNombre() + " actualizado correctamente");
    }

}
