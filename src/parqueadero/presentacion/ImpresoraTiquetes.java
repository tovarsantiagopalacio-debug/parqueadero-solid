package parqueadero.presentacion;

import java.util.Optional;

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
        System.out.println("Vehiculo: " + registro.getTipo().nombre() + " " + registro.getIdentificador());
        System.out.println("Cliente:  " + registro.getCliente().getNombre());
        System.out.println("Entrada:  " + registro.getHoraEntrada().toLocalTime());
        System.out.println("==============================");
        System.out.println();
    }

    public void imprimirSalida(Registro registro, long horas, Optional<String> referencia) {
        System.out.println("==============================");
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      TIQUETE DE SALIDA");
        System.out.println("==============================");
        System.out.println("Vehiculo: " + registro.getTipo().nombre() + " " + registro.getIdentificador());
        System.out.println("Cliente:  " + registro.getCliente().getNombre());
        System.out.println("Entrada:  " + registro.getHoraEntrada().toLocalTime());
        System.out.println("Salida:   " + registro.getHoraSalida().toLocalTime());
        System.out.println("Tiempo:   " + horas + " h");
        // CAMBIO (LSP): el plan del cliente sabe cómo mostrar su valor ("Mensualidad" o pesos).
        System.out.println("Valor:    "
                + registro.getCliente().getPlan().describirValor(FormatoMoneda.pesos(registro.getValor())));
        System.out.println("Pago:     " + registro.getMedioPago().nombre());
        // CAMBIO (OCP): la referencia es opcional según el medio de pago (Optional en vez de "").
        referencia.ifPresent(ref -> System.out.println("Ref.:     " + ref));
        System.out.println("==============================");
    }
}
