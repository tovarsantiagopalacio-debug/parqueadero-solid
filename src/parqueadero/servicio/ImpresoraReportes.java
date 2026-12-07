package parqueadero.servicio;

import java.util.List;

import parqueadero.modelo.Registro;

/**
 * Abstracción de lo que el servicio de administración necesita mostrar.
 *
 * CAMBIO (DIP, guía 9): igual que ImpresoraTiquetes, evita que el servicio dependa de
 * System.out. Los tipos de vehículo que salen en el reporte los conoce la implementación
 * (se los entregan al armar la aplicación).
 */
public interface ImpresoraReportes {

    void imprimirCierreDeCaja(Caja caja);

    void imprimirReporteMensual(List<Registro> registros);

    /** Línea en blanco que separa una operación de la siguiente. */
    void imprimirSeparador();
}
