package parqueadero.presentacion;

import java.util.List;
import java.util.Map;

import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;
import parqueadero.pago.MedioPago;
import parqueadero.servicio.Caja;

/**
 * Imprime el cierre de caja y el reporte mensual.
 *
 * CAMBIO (SRP, guía 5): los reportes eran dos métodos más dentro del servicio.
 * Razón de cambio propia: que el parqueadero pida otro formato o más datos en un reporte.
 *
 * CAMBIO (OCP, guía 6): ya no hay una línea escrita a mano por cada medio de pago ni por
 * cada tipo de vehículo. Se recorre lo que se recibe y cada uno aporta su etiqueta. Una
 * camioneta o Daviplata aparecen en los reportes sin modificar esta clase.
 */
public class ImpresoraReportes {

    public void imprimirCierreDeCaja(Caja caja) {
        System.out.println("======= CIERRE DE CAJA =======");
        for (Map.Entry<MedioPago, Double> linea : caja.totalesPorMedio().entrySet()) {
            System.out.println(linea(linea.getKey().etiquetaCierre(), FormatoMoneda.pesos(linea.getValue())));
        }
        System.out.println(linea("Total:", FormatoMoneda.pesos(caja.total())));
        System.out.println("==============================");
        System.out.println();
    }

    public void imprimirReporteMensual(List<Registro> registros, List<TipoVehiculo> tipos) {
        double ingresos = 0;
        for (Registro r : registros) {
            if (!r.isActivo()) {
                ingresos = ingresos + r.getValor();
            }
        }
        System.out.println("====== REPORTE MENSUAL =======");
        for (TipoVehiculo tipo : tipos) {
            int cantidad = 0;
            for (Registro r : registros) {
                if (r.getTipo().nombre().equals(tipo.nombre())) {
                    cantidad++;
                }
            }
            System.out.println(String.format("%-12s%d", tipo.etiquetaReporte(), cantidad));
        }
        System.out.println("Ingresos:   " + FormatoMoneda.pesos(ingresos));
        System.out.println("==============================");
        System.out.println();
    }

    /** Etiqueta alineada a 9 caracteres y un espacio (ej. "Nequi:    $1.800"). */
    private String linea(String etiqueta, String valor) {
        return String.format("%-9s %s", etiqueta, valor);
    }
}
