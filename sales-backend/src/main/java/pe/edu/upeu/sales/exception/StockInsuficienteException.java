package pe.edu.upeu.sales.exception;

/**
 * Se lanza cuando se intenta vender (descontar) más unidades de las que hay en stock.
 * Es un caso particular de conflicto con el estado de los datos: hereda de ConflictException,
 * así que el handler global ya la convierte en 409 sin un @ExceptionHandler adicional.
 * Al ser una RuntimeException, además provoca el rollback de la transacción en curso.
 */
public class StockInsuficienteException extends ConflictException {
    public StockInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
