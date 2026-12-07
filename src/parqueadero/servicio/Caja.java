package parqueadero.servicio;

import java.util.Optional;

/**
 * La caja: aplica el recargo del medio de pago, genera la referencia y acumula los totales
 * del día hasta el cierre.
 *
 * CAMBIO (SRP, guía 5): los tres totales y el consecutivo de Nequi eran campos sueltos del
 * servicio, mezclados con tarifas, tiquetes y correos. Razón de cambio propia: las reglas
 * de recaudo.
 *
 * Nota: todavía tiene un switch por medio de pago; se elimina en la fase OCP.
 */
public class Caja {

    private double totalEfectivo = 0;
    private double totalTarjeta = 0;
    private double totalNequi = 0;
    private int consecutivoNequi = 1000;

    /** Cobra con el medio dado; vacío si el medio de pago no existe. */
    public Optional<ResultadoCobro> cobrar(String medioPago, double valor) {
        String referencia = "";
        switch (medioPago) {
            case "EFECTIVO":
                totalEfectivo = totalEfectivo + valor;
                break;
            case "TARJETA":
                valor = valor + (valor * 0.03);
                totalTarjeta = totalTarjeta + valor;
                break;
            case "NEQUI":
                consecutivoNequi++;
                referencia = "NEQUI-" + consecutivoNequi;
                totalNequi = totalNequi + valor;
                break;
            default:
                return Optional.empty();
        }
        return Optional.of(new ResultadoCobro(valor, referencia));
    }

    public double totalEfectivo() {
        return totalEfectivo;
    }

    public double totalTarjeta() {
        return totalTarjeta;
    }

    public double totalNequi() {
        return totalNequi;
    }

    public double total() {
        return totalEfectivo + totalTarjeta + totalNequi;
    }

    /** Deja los totales en cero (después del cierre de caja). El consecutivo NO se reinicia. */
    public void reiniciar() {
        totalEfectivo = 0;
        totalTarjeta = 0;
        totalNequi = 0;
    }
}
