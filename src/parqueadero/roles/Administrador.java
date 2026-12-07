package parqueadero.roles;

/**
 * CAMBIO (ISP, guía 8): implementa solo OperacionesAdministracion. Antes estaba obligado a
 * implementar registrarEntrada y registrarSalida solo para lanzar una excepción.
 */
public class Administrador implements OperacionesAdministracion {

    private String nombre;
    private OperacionesAdministracion operaciones;

    public Administrador(String nombre, OperacionesAdministracion operaciones) {
        this.nombre = nombre;
        this.operaciones = operaciones;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public void cerrarCaja() {
        operaciones.cerrarCaja();
    }

    @Override
    public void generarReporteMensual() {
        operaciones.generarReporteMensual();
    }

    @Override
    public void enviarCorreoPromocional(String mensaje) {
        operaciones.enviarCorreoPromocional(mensaje);
    }
}
