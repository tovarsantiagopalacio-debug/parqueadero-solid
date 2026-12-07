package parqueadero.roles;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Vehiculo;
import parqueadero.pago.MedioPago;

/**
 * CAMBIO (ISP, guía 8): implementa solo OperacionesTaquilla. Antes estaba obligado a
 * implementar cerrarCaja (lanzaba excepción), generarReporteMensual y
 * enviarCorreoPromocional (métodos vacíos que fingían funcionar).
 *
 * Además depende de la interfaz que necesita y no de la clase concreta del servicio.
 */
public class Taquillero implements OperacionesTaquilla {

    private String nombre;
    private OperacionesTaquilla operaciones;

    public Taquillero(String nombre, OperacionesTaquilla operaciones) {
        this.nombre = nombre;
        this.operaciones = operaciones;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        operaciones.registrarEntrada(vehiculo, cliente, hora);
    }

    @Override
    public void registrarSalida(String identificador, LocalDateTime hora, MedioPago medioPago) {
        operaciones.registrarSalida(identificador, hora, medioPago);
    }
}
