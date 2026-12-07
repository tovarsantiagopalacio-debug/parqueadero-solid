package parqueadero.servicio;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Calcula cuánto cuesta una estadía.
 *
 * CAMBIO (SRP, guía 5): esta responsabilidad ("las reglas de cobro por tiempo y tipo")
 * estaba mezclada dentro de registrarSalida. Su razón de cambio es una sola: que el
 * parqueadero cambie sus tarifas.
 *
 * Nota: todavía tiene un if por tipo de vehículo; se elimina en la fase OCP.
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

    public double valorBase(String tipo, long horas) {
        double valor;
        if (tipo.equals("CARRO")) {
            valor = horas * 4000;
        } else if (tipo.equals("MOTO")) {
            valor = horas * 2000;
        } else if (tipo.equals("BICICLETA")) {
            valor = horas * 500;
        } else {
            valor = 0;
        }
        return valor;
    }
}
