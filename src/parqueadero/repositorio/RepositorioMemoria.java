package parqueadero.repositorio;

import java.util.ArrayList;
import java.util.List;

import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;
import parqueadero.servicio.RepositorioRegistros;

/** CAMBIO (DIP, guía 9): implementa la abstracción RepositorioRegistros definida por los servicios. */
public class RepositorioMemoria implements RepositorioRegistros {

    private List<Registro> registros = new ArrayList<>();

    @Override
    public void guardar(Registro registro) {
        registros.add(registro);
    }

    @Override
    public Registro buscarActivo(String identificador) {
        for (Registro r : registros) {
            if (r.getIdentificador().equals(identificador) && r.isActivo()) {
                return r;
            }
        }
        return null;
    }

    // CAMBIO (OCP): recibe el TipoVehiculo en vez de un String; se compara por nombre.
    @Override
    public int contarActivosPorTipo(TipoVehiculo tipo) {
        int cantidad = 0;
        for (Registro r : registros) {
            if (r.getTipo().nombre().equals(tipo.nombre()) && r.isActivo()) {
                cantidad++;
            }
        }
        return cantidad;
    }

    @Override
    public List<Registro> listar() {
        return registros;
    }
}
