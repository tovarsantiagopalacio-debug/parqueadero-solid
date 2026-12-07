package parqueadero.pago;

import java.util.Optional;

/**
 * Pago con Daviplata: sin recargo y con referencia "DAVIPLATA-" + consecutivo (el primero es 2001).
 *
 * PARTE 3 (extensión): se agregó CREANDO esta clase y registrándola en Main. La caja, el
 * servicio y los reportes no se modificaron: el cierre de caja muestra la línea "Daviplata:"
 * porque recorre los medios de pago que recibe.
 */
public class Daviplata implements MedioPago {

    private int consecutivo = 2000;

    @Override
    public String nombre() {
        return "DAVIPLATA";
    }

    @Override
    public String etiquetaCierre() {
        return "Daviplata:";
    }

    @Override
    public double aplicarRecargo(double valor) {
        return valor;
    }

    @Override
    public Optional<String> generarReferencia() {
        consecutivo++;
        return Optional.of("DAVIPLATA-" + consecutivo);
    }
}
