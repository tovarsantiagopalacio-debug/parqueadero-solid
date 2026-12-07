package parqueadero.pago;

import java.util.Optional;

/**
 * Pago con Nequi: sin recargo y con referencia "NEQUI-" + consecutivo (el primero es 1001).
 * El consecutivo es estado propio de este medio de pago, ya no un campo suelto de la caja.
 */
public class Nequi implements MedioPago {

    private int consecutivo = 1000;

    @Override
    public String nombre() {
        return "NEQUI";
    }

    @Override
    public String etiquetaCierre() {
        return "Nequi:";
    }

    @Override
    public double aplicarRecargo(double valor) {
        return valor;
    }

    @Override
    public Optional<String> generarReferencia() {
        consecutivo++;
        return Optional.of("NEQUI-" + consecutivo);
    }
}
