package parqueadero.presentacion;

import java.util.Optional;

import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;
import parqueadero.servicio.ImpresoraTiquetes;

/**
 * Imprime los tiquetes de entrada y de salida en la consola.
 *
 * CAMBIO (DIP, guía 9): ahora implementa la interfaz ImpresoraTiquetes (que define el servicio)
 * y concentra TODO el System.out de taquilla, incluidos los avisos de "sin cupo" y
 * "no se encontró", que antes estaban dentro del servicio.
 *
 * CAMBIO (SRP, guía 5): imprimir era una de las 7 cosas que hacía ParqueaderoService.
 * Razón de cambio propia: que el parqueadero cambie el formato del tiquete.
 */
public class ImpresoraTiquetesConsola implements ImpresoraTiquetes {

    @Override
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

    @Override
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

    @Override
    public void imprimirSinCupo(TipoVehiculo tipo, String identificador) {
        System.out.println("No hay cupo para " + tipo.nombre() + " (" + identificador + ")");
        System.out.println();
    }

    @Override
    public void imprimirNoEncontrado(String identificador) {
        System.out.println("No se encontro el vehiculo " + identificador);
        System.out.println();
    }

    @Override
    public void imprimirSeparador() {
        System.out.println();
    }
}
