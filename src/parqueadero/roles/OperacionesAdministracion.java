package parqueadero.roles;

/**
 * Lo que necesita quien administra: cerrar caja, ver reportes y mandar promociones.
 *
 * CAMBIO (ISP, guía 8): la otra mitad de la antigua OperacionesParqueadero. El
 * administrador ya no está obligado a implementar registrarEntrada y registrarSalida.
 */
public interface OperacionesAdministracion {

    void cerrarCaja();

    void generarReporteMensual();

    void enviarCorreoPromocional(String mensaje);
}
