package parqueadero.pago;

import java.util.Optional;

/** Pago con tarjeta: recargo del 3 % y sin referencia. */
public class Tarjeta implements MedioPago {

    @Override
    public String nombre() {
        return "TARJETA";
    }

    @Override
    public String etiquetaCierre() {
        return "Tarjeta:";
    }

    @Override
    public double aplicarRecargo(double valor) {
        return valor + (valor * 0.03);
    }

    @Override
    public Optional<String> generarReferencia() {
        return Optional.empty();
    }
}
