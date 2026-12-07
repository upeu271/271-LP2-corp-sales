package pe.edu.upeu.sales.exception;

/** Se lanza cuando se pide un recurso (por id) que no existe; el handler global la convierte en 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String mensaje) {
        super(mensaje);
    }
}
