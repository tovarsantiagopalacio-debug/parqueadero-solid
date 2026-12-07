package parqueadero.servicio;

import java.util.OptionalInt;

/**
 * Sabe cuántos cupos tiene cada tipo de vehículo.
 *
 * CAMBIO (SRP, guía 5): la regla de cupos estaba en un switch dentro de registrarEntrada.
 * Razón de cambio propia: que el parqueadero amplíe o reduzca cupos.
 *
 * Devuelve OptionalInt vacío si el tipo no existe (antes el servicio imprimía el mensaje
 * "Tipo de vehiculo no soportado" dentro del propio switch).
 */
public class ControlCupos {

    public OptionalInt cuposDe(String tipo) {
        switch (tipo) {
            case "CARRO":
                return OptionalInt.of(2);
            case "MOTO":
                return OptionalInt.of(3);
            case "BICICLETA":
                return OptionalInt.of(5);
            default:
                return OptionalInt.empty();
        }
    }
}
