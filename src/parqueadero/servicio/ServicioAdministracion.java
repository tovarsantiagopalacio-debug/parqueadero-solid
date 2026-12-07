package parqueadero.servicio;

import parqueadero.modelo.Registro;
import parqueadero.roles.OperacionesAdministracion;

/**
 * Casos de uso de la administración: cerrar caja, generar el reporte mensual y mandar la
 * promoción por correo.
 *
 * CAMBIO (DIP, guía 9 + SRP/ISP): la otra mitad de la antigua ParqueaderoService. Cumple SOLO
 * OperacionesAdministracion y recibe sus colaboradoras por constructor (abstracciones para lo
 * técnico). La Caja y el repositorio son los MISMOS objetos que usa la taquilla: se comparten
 * porque Main los crea una sola vez.
 */
public class ServicioAdministracion implements OperacionesAdministracion {

    private final RepositorioRegistros repositorio;
    private final Notificador notificador;
    private final Caja caja;
    private final ImpresoraReportes reportes;

    public ServicioAdministracion(RepositorioRegistros repositorio, Notificador notificador, Caja caja,
            ImpresoraReportes reportes) {
        this.repositorio = repositorio;
        this.notificador = notificador;
        this.caja = caja;
        this.reportes = reportes;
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
        reportes.imprimirSeparador();
    }
}
