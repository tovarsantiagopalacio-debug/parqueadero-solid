package parqueadero.pago;

import java.util.Optional;

/**
 * Lo que VARÍA entre pagar en efectivo, con tarjeta o con Nequi (y mañana con Daviplata).
 *
 * CAMBIO (OCP, guía 6): el medio de pago era un String evaluado con una selección múltiple en Caja
 * (recargo, referencia y total de cada medio) y repetido en el cierre de caja. Agregar un
 * medio obligaba a editar esos métodos. Ahora cada medio es una clase con sus propias reglas.
 */
public interface MedioPago {

    /** Nombre que se imprime en el tiquete (ej. "EFECTIVO"). */
    String nombre();

    /** Etiqueta de su línea en el cierre de caja (ej. "Efectivo:"). */
    String etiquetaCierre();

    /** Valor final a cobrar con este medio (aplica el recargo si lo hay). */
    double aplicarRecargo(double valor);

    /** Referencia de la transacción, si este medio genera una. */
    Optional<String> generarReferencia();
}
