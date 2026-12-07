package parqueadero.presentacion;

import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Registro;

/**
 * Imprime los tiquetes de entrada y de salida.
 *
 * CAMBIO (SRP, guía 5): imprimir era una de las 7 cosas que hacía ParqueaderoService.
 * Razón de cambio propia: que el parqueadero cambie el formato del tiquete.
 */
public class ImpresoraTiquetes {

    public void imprimirEntrada(Registro registro) {
        System.out.println("==============================");
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      TIQUETE DE ENTRADA");
        System.out.println("==============================");
        System.out.println("Vehiculo: " + registro.getTipo() + " " + registro.getIdentificador());
        System.out.println("Cliente:  " + registro.getCliente().getNombre());
        System.out.println("Entrada:  " + registro.getHoraEntrada().toLocalTime());
        System.out.println("==============================");
        System.out.println();
    }

    public void imprimirSalida(Registro registro, long horas, String referencia) {
        System.out.println("==============================");
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      TIQUETE DE SALIDA");
        System.out.println("==============================");
        System.out.println("Vehiculo: " + registro.getTipo() + " " + registro.getIdentificador());
        System.out.println("Cliente:  " + registro.getCliente().getNombre());
        System.out.println("Entrada:  " + registro.getHoraEntrada().toLocalTime());
        System.out.println("Salida:   " + registro.getHoraSalida().toLocalTime());
        System.out.println("Tiempo:   " + horas + " h");
        if (registro.getCliente() instanceof ClienteMensualidad) {
            System.out.println("Valor:    Mensualidad");
        } else {
            System.out.println("Valor:    " + FormatoMoneda.pesos(registro.getValor()));
        }
        System.out.println("Pago:     " + registro.getMedioPago());
        if (!referencia.equals("")) {
            System.out.println("Ref.:     " + referencia);
        }
        System.out.println("==============================");
    }
}
