package pe.edu.upeu.sales.exception;

/**
 * Se lanza al intentar anular una venta que ya está ANULADA (semana 9).
 * Anularla otra vez repondría el stock dos veces: es un conflicto con el estado actual de la venta.
 * Hereda de ConflictException, así que el handler global la responde con 409 sin código extra
 * (bomerp agrega un @ExceptionHandler propio; aquí no hace falta).
 */
public class VentaYaAnuladaException extends ConflictException {
    public VentaYaAnuladaException(String mensaje) {
        super(mensaje);
    }
}
