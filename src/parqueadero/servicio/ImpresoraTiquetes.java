package parqueadero.servicio;

import java.util.Optional;

import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;

/**
 * Abstracción de lo que el servicio de taquilla necesita mostrar en pantalla o en papel.
 *
 * CAMBIO (DIP, guía 9): el servicio escribía directamente con System.out (detalle técnico
 * dentro de la lógica de negocio). Ahora pide mostrar "un tiquete" o "un aviso" sin saber
 * cómo ni dónde se imprime (consola hoy, impresora térmica mañana).
 */
public interface ImpresoraTiquetes {

    void imprimirEntrada(Registro registro);

    void imprimirSalida(Registro registro, long horas, Optional<String> referencia);

    void imprimirSinCupo(TipoVehiculo tipo, String identificador);

    void imprimirNoEncontrado(String identificador);

    /** Línea en blanco que separa una operación de la siguiente. */
    void imprimirSeparador();
}
