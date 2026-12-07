package parqueadero.servicio;

/**
 * Resultado de cobrar con un medio de pago: el valor final (con recargo si aplica) y la
 * referencia de la transacción ("" si ese medio no genera referencia).
 */
public record ResultadoCobro(double valor, String referencia) {
}
