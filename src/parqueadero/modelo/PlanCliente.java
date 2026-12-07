package parqueadero.modelo;

/**
 * Cómo se le cobra a un cliente según su plan (normal, estudiante, mensualidad...).
 *
 * CAMBIO (LSP, guía 7 / composición, guía 4): ClienteMensualidad era una subclase de Cliente
 * que rompía el contrato de pagar() lanzando la excepción de 'operación no soportada', y el servicio
 * preguntaba por el tipo concreto si el cliente era "mensualidad" en 3 lugares. Además el
 * descuento de estudiante era un boolean evaluado con un if en el servicio.
 *
 * Ahora lo que VARÍA (la regla de cobro) es un objeto que el cliente TIENE (composición),
 * y todos los planes cumplen el mismo contrato: reciben un valor y devuelven el valor a cobrar.
 * Un plan nuevo es una clase nueva; Cliente y el servicio no se tocan.
 */
public interface PlanCliente {

    /** Valor que se le cobra al cliente a partir del valor base de la tarifa. */
    double aplicar(double valorBase);

    /** Cómo se muestra el valor en el tiquete (por defecto, el valor ya formateado). */
    String describirValor(String valorFormateado);
}
