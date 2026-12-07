package parqueadero.servicio;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import parqueadero.pago.MedioPago;

/**
 * La caja: acumula, por medio de pago, lo recaudado en el día hasta el cierre.
 *
 * CAMBIO (OCP, guía 6): antes tenía un campo y un case por cada medio (totalEfectivo,
 * totalTarjeta, totalNequi). Ahora guarda un total por cada MedioPago que recibe en el
 * constructor (en ese orden), sin conocer cuáles son. Un medio nuevo se agrega a la lista
 * al armar la aplicación y la caja no cambia.
 *
 * El recargo y la referencia dejaron de ser asunto de la caja: son reglas de cada medio.
 */
public class Caja {

    private final Map<MedioPago, Double> totales = new LinkedHashMap<>();

    public Caja(List<MedioPago> medios) {
        for (MedioPago medio : medios) {
            totales.put(medio, 0.0);
        }
    }

    public void registrar(MedioPago medio, double valor) {
        if (!totales.containsKey(medio)) {
            throw new IllegalArgumentException("Medio de pago no registrado en la caja: " + medio.nombre());
        }
        totales.put(medio, totales.get(medio) + valor);
    }

    /** Totales por medio de pago, en el orden en que se registraron los medios. */
    public Map<MedioPago, Double> totalesPorMedio() {
        return Collections.unmodifiableMap(totales);
    }

    public double total() {
        double suma = 0;
        for (double valor : totales.values()) {
            suma = suma + valor;
        }
        return suma;
    }

    /** Deja los totales en cero (después del cierre de caja). */
    public void reiniciar() {
        totales.replaceAll((medio, valor) -> 0.0);
    }
}
