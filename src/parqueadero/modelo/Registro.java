package parqueadero.modelo;

import java.time.LocalDateTime;

import parqueadero.pago.MedioPago;

/**
 * Un paso por el parqueadero: desde que entra un vehículo hasta que sale.
 *
 * CAMBIO (SRP + encapsulamiento, guías 1 y 5): antes era una "bolsa de datos" con campos
 * públicos que cualquiera podía modificar (olor: obsesión por los primitivos / sin reglas).
 * Ahora los campos son privados y la única forma de cerrar el registro es {@link #cerrar},
 * así el estado siempre queda consistente (si hay salida, ya no está activo).
 *
 * CAMBIO (OCP): el tipo y el medio de pago son objetos (TipoVehiculo, MedioPago), no Strings.
 */
public class Registro {

    private final String identificador;
    private final TipoVehiculo tipo;
    private final Cliente cliente;
    private final LocalDateTime horaEntrada;
    private LocalDateTime horaSalida;
    private double valor;
    private MedioPago medioPago;
    private boolean activo;

    public Registro(String identificador, TipoVehiculo tipo, Cliente cliente, LocalDateTime horaEntrada) {
        this.identificador = identificador;
        this.tipo = tipo;
        this.cliente = cliente;
        this.horaEntrada = horaEntrada;
        this.activo = true;
    }

    /** Registra la salida: guarda hora, valor y medio de pago, y deja el registro inactivo. */
    public void cerrar(LocalDateTime horaSalida, double valor, MedioPago medioPago) {
        this.horaSalida = horaSalida;
        this.valor = valor;
        this.medioPago = medioPago;
        this.activo = false;
    }

    public String getIdentificador() {
        return identificador;
    }

    public TipoVehiculo getTipo() {
        return tipo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getHoraEntrada() {
        return horaEntrada;
    }

    public LocalDateTime getHoraSalida() {
        return horaSalida;
    }

    public double getValor() {
        return valor;
    }

    public MedioPago getMedioPago() {
        return medioPago;
    }

    public boolean isActivo() {
        return activo;
    }
}
