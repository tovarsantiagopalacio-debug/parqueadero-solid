package parqueadero.servicio;

import java.util.List;

import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;

/**
 * Abstracción del almacenamiento de registros, diseñada según lo que NECESITAN los servicios.
 *
 * CAMBIO (DIP, guía 9): los servicios creaban ellos mismos el RepositorioMemoria y dependían de ese
 * detalle técnico. Ahora dependen de esta interfaz (que vive junto a ellos, en el módulo
 * "de alto nivel") y el detalle (memoria hoy, base de datos mañana) depende de ella: se
 * "invierte" la dependencia. También permite probar con un repositorio falso.
 */
public interface RepositorioRegistros {

    void guardar(Registro registro);

    /** El registro activo con ese identificador, o null si no hay. */
    Registro buscarActivo(String identificador);

    int contarActivosPorTipo(TipoVehiculo tipo);

    List<Registro> listar();
}
