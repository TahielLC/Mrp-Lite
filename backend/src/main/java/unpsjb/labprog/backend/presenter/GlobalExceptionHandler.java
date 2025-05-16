package unpsjb.labprog.backend.presenter;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import unpsjb.labprog.backend.Response;
import unpsjb.labprog.backend.business.ProductoNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    /**
     * Atrapa cualquier DataIntegrityViolationException lanzada desde los
     * controllers
     * (por ejemplo, unique constraints, foreign keys, not null, etc.)
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        String mensaje = "Error de integridad: ya existe un registro con ese valor único.";
        // Uso directamente response para indicar 409
        return Response.response(HttpStatus.CONFLICT, mensaje, null);
    }

    /**
     * Ejemplo de cómo atrapar cualquier otra excepción no controlada
     */
    // @ExceptionHandler(Exception.class)
    // public ResponseEntity<Object> handleAllOtherExceptions(Exception ex) {
    // String mensaje = "Ocurrió un error interno. Contacte al administrador.";
    // return Response.response(HttpStatus.INTERNAL_SERVER_ERROR, mensaje, null);
    // }

    @ExceptionHandler(ProductoNotFoundException.class)
    public ResponseEntity<Object> handleProductoNotFound(ProductoNotFoundException ex) {
        return Response.notImplemented(ex.getMessage());
    }

}
