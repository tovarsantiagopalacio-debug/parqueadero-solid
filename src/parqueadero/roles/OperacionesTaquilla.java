package parqueadero.roles;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Vehiculo;
import parqueadero.pago.MedioPago;

/**
 * Lo que necesita quien atiende la taquilla: registrar entradas y salidas.
 *
 * CAMBIO (ISP, guía 8): era la mitad de OperacionesParqueadero, una interfaz "gorda" de
 * 5 métodos. Se diseña según lo que necesita su CLIENTE (el taquillero), no según lo que
 * el servicio sabe hacer.
 */
public interface OperacionesTaquilla {

    void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora);

    void registrarSalida(String identificador, LocalDateTime hora, MedioPago medioPago);
}
