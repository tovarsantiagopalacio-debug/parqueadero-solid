package parqueadero.servicio;

import java.time.Duration;
import java.time.LocalDateTime;

import parqueadero.modelo.TipoVehiculo;

/**
 * Calcula cuánto cuesta una estadía.
 *
 * CAMBIO (OCP, guía 6): se eliminó la cadena de if por tipo de vehículo. Ahora le pregunta
 * la tarifa al propio tipo (polimorfismo). Un tipo nuevo no obliga a modificar esta clase.
 */
public class Tarifario {

    /** Horas cobradas: hora o fracción (1 h 10 min cuenta como 2 horas). */
    public long horasCobradas(LocalDateTime entrada, LocalDateTime salida) {
        long minutos = Duration.between(entrada, salida).toMinutes();
        long horas = minutos / 60;
        if (minutos % 60 != 0) {
            horas = horas + 1;
        }
        return horas;
    }

    public double valorBase(TipoVehiculo tipo, long horas) {
        return horas * tipo.tarifaPorHora();
    }
}
