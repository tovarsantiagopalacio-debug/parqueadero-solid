package parqueadero.servicio;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.OptionalInt;

import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.presentacion.ImpresoraReportes;
import parqueadero.presentacion.ImpresoraTiquetes;
import parqueadero.repositorio.RepositorioMemoria;

/**
 * CAMBIO (SRP, guía 5): antes esta clase hacía todo (cupos, tarifas, cobro, tiquetes,
 * totales de caja, reportes y correos: "clase dios", baja cohesión). Ahora solo ORQUESTA el
 * flujo de entrada y salida y delega cada responsabilidad en una clase propia:
 * Tarifario, ControlCupos, Caja, ImpresoraTiquetes e ImpresoraReportes.
 *
 * Pendiente para otras fases: las dependencias se siguen creando con new (DIP), todavía hay
 * instanceof y condicionales por tipo (LSP/OCP).
 */
public class ParqueaderoService {

    private RepositorioMemoria repositorio = new RepositorioMemoria();
    private NotificadorCorreo notificador = new NotificadorCorreo();
    private Tarifario tarifario = new Tarifario();
    private ControlCupos controlCupos = new ControlCupos();
    private Caja caja = new Caja();
    private ImpresoraTiquetes tiquetes = new ImpresoraTiquetes();
    private ImpresoraReportes reportes = new ImpresoraReportes();

    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        String identificador;
        if (vehiculo instanceof Bicicleta) {
            identificador = ((Bicicleta) vehiculo).getCodigoFicha();
        } else {
            identificador = vehiculo.getPlaca();
        }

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

    public void registrarSalida(String identificador, LocalDateTime hora, String medioPago) {
        Registro registro = repositorio.buscarActivo(identificador);
        if (registro == null) {
            System.out.println("No se encontro el vehiculo " + identificador);
            System.out.println();
            return;
        }

        long horas = tarifario.horasCobradas(registro.getHoraEntrada(), hora);
        double valor = tarifario.valorBase(registro.getTipo(), horas);

        if (registro.getCliente().isEstudiante()) {
            valor = valor - (valor * 0.10);
        }

        if (registro.getCliente() instanceof ClienteMensualidad) {
            valor = 0;
        }

        Optional<ResultadoCobro> cobro = caja.cobrar(medioPago, valor);
        if (cobro.isEmpty()) {
            System.out.println("Medio de pago no valido: " + medioPago);
            System.out.println();
            return;
        }
        valor = cobro.get().valor();
        String referencia = cobro.get().referencia();

        if (!(registro.getCliente() instanceof ClienteMensualidad)) {
            registro.getCliente().pagar(valor);
        }

        registro.cerrar(hora, valor, medioPago);

        tiquetes.imprimirSalida(registro, horas, referencia);

        if (registro.getCliente().getCorreo() != null) {
            notificador.enviar(registro.getCliente().getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.getIdentificador() + " salio a las " + hora.toLocalTime() + ".");
        }
        System.out.println();
    }

    public void cerrarCaja() {
        reportes.imprimirCierreDeCaja(caja);
        caja.reiniciar();
    }

    public void generarReporteMensual() {
        reportes.imprimirReporteMensual(repositorio.listar());
    }

    public void enviarCorreoPromocional(String mensaje) {
        for (Registro r : repositorio.listar()) {
            if (r.getCliente().getCorreo() != null) {
                notificador.enviar(r.getCliente().getCorreo(), "Promocion", mensaje);
            }
        }
        System.out.println();
    }
}
