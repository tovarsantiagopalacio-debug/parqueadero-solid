package parqueadero.servicio;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.presentacion.ImpresoraReportes;
import parqueadero.pago.MedioPago;
import parqueadero.presentacion.ImpresoraTiquetes;
import parqueadero.repositorio.RepositorioMemoria;
import parqueadero.roles.OperacionesAdministracion;
import parqueadero.roles.OperacionesTaquilla;

/**
 * CAMBIO (SRP, guía 5): antes esta clase hacía todo (cupos, tarifas, cobro, tiquetes,
 * totales de caja, reportes y correos: "clase dios", baja cohesión). Ahora solo ORQUESTA el
 * flujo de entrada y salida y delega cada responsabilidad en una clase propia:
 * Tarifario, ControlCupos, Caja, ImpresoraTiquetes e ImpresoraReportes.
 *
 * Pendiente para la fase DIP: el repositorio, el notificador y las impresoras se siguen
 * creando con new dentro de esta clase.
 */
public class ParqueaderoService implements OperacionesTaquilla, OperacionesAdministracion {
    // CAMBIO (ISP): el servicio cumple las dos interfaces pequeñas; cada rol recibe solo la suya.


    private RepositorioMemoria repositorio = new RepositorioMemoria();
    private NotificadorCorreo notificador = new NotificadorCorreo();
    private Tarifario tarifario = new Tarifario();
    private Caja caja;
    private ImpresoraTiquetes tiquetes = new ImpresoraTiquetes();
    private ImpresoraReportes reportes = new ImpresoraReportes();
    private final List<TipoVehiculo> tiposVehiculo;

    /**
     * CAMBIO (OCP): el servicio ya no conoce cuáles tipos de vehículo ni cuáles medios de pago
     * existen; se los entregan al armar la aplicación (Main). Así una camioneta o Daviplata
     * no obligan a modificar esta clase.
     */
    public ParqueaderoService(List<TipoVehiculo> tiposVehiculo, List<MedioPago> mediosPago) {
        this.tiposVehiculo = tiposVehiculo;
        this.caja = new Caja(mediosPago);
    }

    @Override
    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        // CAMBIO (LSP): todo vehículo tiene identificador; ya no se pregunta por el tipo concreto (Bicicleta).
        String identificador = vehiculo.getIdentificador();

        // CAMBIO (OCP): los cupos los dice el propio tipo (antes, un switch por tipo en esta clase).
        // Ya no existe el caso "tipo no soportado": un tipo siempre es un TipoVehiculo válido.
        if (repositorio.contarActivosPorTipo(vehiculo.getTipo()) >= vehiculo.getTipo().cupos()) {
            System.out.println("No hay cupo para " + vehiculo.getTipo().nombre() + " (" + identificador + ")");
            System.out.println();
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
            System.out.println("No se encontro el vehiculo " + identificador);
            System.out.println();
            return;
        }

        long horas = tarifario.horasCobradas(registro.getHoraEntrada(), hora);
        double valor = tarifario.valorBase(registro.getTipo(), horas);

        // CAMBIO (LSP/composición): el plan del cliente decide cuánto paga (estudiante,
        // mensualidad...). Antes eran un if sobre un boolean y una pregunta por el tipo concreto del cliente.
        valor = registro.getCliente().getPlan().aplicar(valor);

        // CAMBIO (OCP): cada medio de pago sabe su recargo y su referencia (antes, un switch en
        // Caja). Ya no existe el caso "medio no valido": un medio siempre es un MedioPago válido.
        valor = medioPago.aplicarRecargo(valor);
        Optional<String> referencia = medioPago.generarReferencia();
        caja.registrar(medioPago, valor);

        // CAMBIO (LSP): pagar() siempre funciona; con mensualidad el valor es 0.
        registro.getCliente().pagar(valor);

        registro.cerrar(hora, valor, medioPago);

        tiquetes.imprimirSalida(registro, horas, referencia);

        if (registro.getCliente().getCorreo() != null) {
            notificador.enviar(registro.getCliente().getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.getIdentificador() + " salio a las " + hora.toLocalTime() + ".");
        }
        System.out.println();
    }

    @Override
    public void cerrarCaja() {
        reportes.imprimirCierreDeCaja(caja);
        caja.reiniciar();
    }

    @Override
    public void generarReporteMensual() {
        reportes.imprimirReporteMensual(repositorio.listar(), tiposVehiculo);
    }

    @Override
    public void enviarCorreoPromocional(String mensaje) {
        for (Registro r : repositorio.listar()) {
            if (r.getCliente().getCorreo() != null) {
                notificador.enviar(r.getCliente().getCorreo(), "Promocion", mensaje);
            }
        }
        System.out.println();
    }
}
