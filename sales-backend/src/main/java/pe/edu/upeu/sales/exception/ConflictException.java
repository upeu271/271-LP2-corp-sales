package pe.edu.upeu.sales.exception;

/**
 * Se lanza cuando la operación es válida en forma pero choca con el estado actual de los datos
 * (p. ej. eliminar una categoría que todavía tiene productos). El handler global la convierte en 409.
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String mensaje) {
        super(mensaje);
    }
}
