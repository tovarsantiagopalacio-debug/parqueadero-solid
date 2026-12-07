package parqueadero.servicio;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.OptionalInt;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.presentacion.ImpresoraReportes;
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
 * Pendiente para otras fases: las dependencias se siguen creando con new (DIP) y todavía hay
 * condicionales por tipo de vehículo y medio de pago (OCP).
 */
public class ParqueaderoService implements OperacionesTaquilla, OperacionesAdministracion {
    // CAMBIO (ISP): el servicio cumple las dos interfaces pequeñas; cada rol recibe solo la suya.


    private RepositorioMemoria repositorio = new RepositorioMemoria();
    private NotificadorCorreo notificador = new NotificadorCorreo();
    private Tarifario tarifario = new Tarifario();
    private ControlCupos controlCupos = new ControlCupos();
    private Caja caja = new Caja();
    private ImpresoraTiquetes tiquetes = new ImpresoraTiquetes();
    private ImpresoraReportes reportes = new ImpresoraReportes();

    @Override
    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        // CAMBIO (LSP): todo vehículo tiene identificador; ya no se pregunta por el tipo concreto (Bicicleta).
        String identificador = vehiculo.getIdentificador();

        OptionalInt cupos = controlCupos.cuposDe(vehiculo.getTipo());
        if (cupos.isEmpty()) {
            System.out.println("Tipo de vehiculo no soportado: " + vehiculo.getTipo());
            return;
        }

        if (repositorio.contarActivosPorTipo(vehiculo.getTipo()) >= cupos.getAsInt()) {
            System.out.println("No hay cupo para " + vehiculo.getTipo() + " (" + identificador + ")");
            System.out.println();
            return;
        }

        Registro registro = new Registro(identificador, vehiculo.getTipo(), cliente, hora);
        repositorio.guardar(registro);
        tiquetes.imprimirEntrada(registro);
    }

    @Override
    public void registrarSalida(String identificador, LocalDateTime hora, String medioPago) {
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

        Optional<ResultadoCobro> cobro = caja.cobrar(medioPago, valor);
        if (cobro.isEmpty()) {
            System.out.println("Medio de pago no valido: " + medioPago);
            System.out.println();
            return;
        }
        valor = cobro.get().valor();
        String referencia = cobro.get().referencia();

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
        reportes.imprimirReporteMensual(repositorio.listar());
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
