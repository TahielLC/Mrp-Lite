package unpsjb.labprog.backend.business;

public class ProductoNotFoundException extends RuntimeException {
    public ProductoNotFoundException() {
        super();
    }

    public ProductoNotFoundException(String message) {
        super(message);
    }

    public ProductoNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
