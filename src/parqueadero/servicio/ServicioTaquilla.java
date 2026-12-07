package parqueadero.servicio;

import java.time.LocalDateTime;
import java.util.Optional;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.pago.MedioPago;
import parqueadero.roles.OperacionesTaquilla;

/**
 * Casos de uso de la taquilla: registrar la entrada y la salida de un vehículo.
 *
 * CAMBIO (DIP, guía 9 + SRP/ISP): reemplaza a ParqueaderoService, que atendía a dos roles
 * distintos y creaba sus dependencias con new. Ahora:
 *  - cumple SOLO OperacionesTaquilla (la mitad que necesita el taquillero);
 *  - recibe TODAS sus colaboradoras por constructor y solo conoce abstracciones para lo
 *    técnico (RepositorioRegistros, Notificador, ImpresoraTiquetes). No hace ningún new ni
 *    ningún System.out;
 *  - la lista de parámetros se mantuvo en 5 (con una sola clase eran 6 más los tipos).
 */
public class ServicioTaquilla implements OperacionesTaquilla {

    private final RepositorioRegistros repositorio;
    private final Notificador notificador;
    private final Tarifario tarifario;
    private final Caja caja;
    private final ImpresoraTiquetes tiquetes;

    public ServicioTaquilla(RepositorioRegistros repositorio, Notificador notificador, Tarifario tarifario,
            Caja caja, ImpresoraTiquetes tiquetes) {
        this.repositorio = repositorio;
        this.notificador = notificador;
        this.tarifario = tarifario;
        this.caja = caja;
        this.tiquetes = tiquetes;
    }

    @Override
    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        String identificador = vehiculo.getIdentificador();

        if (repositorio.contarActivosPorTipo(vehiculo.getTipo()) >= vehiculo.getTipo().cupos()) {
            tiquetes.imprimirSinCupo(vehiculo.getTipo(), identificador);
            return;
        }

        Registro registro = new Registro(identificador, vehiculo.getTipo(), cliente, hora);
        repositorio.guardar(registro);
        tiquetes.imprimirEntrada(registro);
    }

    @Override
    public void registrarSalida(String identificador, LocalDateTime hora, MedioPago medioPago) {
        Registro registro = repositorio.buscarActivo(identificador);
        if (registro == null) {
            tiquetes.imprimirNoEncontrado(identificador);
            return;
        }

        long horas = tarifario.horasCobradas(registro.getHoraEntrada(), hora);
        double valor = tarifario.valorBase(registro.getTipo(), horas);
        valor = registro.getCliente().getPlan().aplicar(valor);
        valor = medioPago.aplicarRecargo(valor);
        Optional<String> referencia = medioPago.generarReferencia();
        caja.registrar(medioPago, valor);
        registro.getCliente().pagar(valor);
        registro.cerrar(hora, valor, medioPago);

        tiquetes.imprimirSalida(registro, horas, referencia);

        if (registro.getCliente().getCorreo() != null) {
            notificador.enviar(registro.getCliente().getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.getIdentificador() + " salio a las " + hora.toLocalTime() + ".");
        }
        tiquetes.imprimirSeparador();
    }
}
