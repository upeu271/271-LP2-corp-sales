package pe.edu.upeu.sales.exception;

/**
 * Se lanza cuando los parámetros tienen el formato correcto pero juntos no tienen sentido
 * (p. ej. un rango de fechas con 'desde' posterior a 'hasta'). El handler global la convierte en 400.
 */
public class SolicitudInvalidaException extends RuntimeException {
    public SolicitudInvalidaException(String mensaje) {
        super(mensaje);
    }
}
