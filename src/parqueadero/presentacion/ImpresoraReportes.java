package parqueadero.presentacion;

import java.util.List;

import parqueadero.modelo.Registro;
import parqueadero.servicio.Caja;

/**
 * Imprime el cierre de caja y el reporte mensual.
 *
 * CAMBIO (SRP, guía 5): los reportes eran dos métodos más dentro del servicio.
 * Razón de cambio propia: que el parqueadero pida otro formato o más datos en un reporte.
 */
public class ImpresoraReportes {

    public void imprimirCierreDeCaja(Caja caja) {
        System.out.println("======= CIERRE DE CAJA =======");
        System.out.println("Efectivo: " + FormatoMoneda.pesos(caja.totalEfectivo()));
        System.out.println("Tarjeta:  " + FormatoMoneda.pesos(caja.totalTarjeta()));
        System.out.println("Nequi:    " + FormatoMoneda.pesos(caja.totalNequi()));
        System.out.println("Total:    " + FormatoMoneda.pesos(caja.total()));
        System.out.println("==============================");
        System.out.println();
    }

    public void imprimirReporteMensual(List<Registro> registros) {
        int carros = 0;
        int motos = 0;
        int bicicletas = 0;
        double ingresos = 0;
        for (Registro r : registros) {
            if (r.getTipo().equals("CARRO")) {
                carros++;
            } else if (r.getTipo().equals("MOTO")) {
                motos++;
            } else if (r.getTipo().equals("BICICLETA")) {
                bicicletas++;
            }
            if (!r.isActivo()) {
                ingresos = ingresos + r.getValor();
            }
        }
        System.out.println("====== REPORTE MENSUAL =======");
        System.out.println("Carros:     " + carros);
        System.out.println("Motos:      " + motos);
        System.out.println("Bicicletas: " + bicicletas);
        System.out.println("Ingresos:   " + FormatoMoneda.pesos(ingresos));
        System.out.println("==============================");
        System.out.println();
    }
}
