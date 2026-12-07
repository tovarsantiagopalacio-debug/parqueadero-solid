package parqueadero.pago;

import java.util.Optional;

/** Pago en efectivo: sin recargo y sin referencia. */
public class Efectivo implements MedioPago {

    @Override
    public String nombre() {
        return "EFECTIVO";
    }

    @Override
    public String etiquetaCierre() {
        return "Efectivo:";
    }

    @Override
    public double aplicarRecargo(double valor) {
        return valor;
    }

    @Override
    public Optional<String> generarReferencia() {
        return Optional.empty();
    }
}
