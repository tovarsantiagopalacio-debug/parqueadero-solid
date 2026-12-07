package parqueadero.repositorio;

import java.util.ArrayList;
import java.util.List;

import parqueadero.modelo.Registro;

public class RepositorioMemoria {

    private List<Registro> registros = new ArrayList<>();

    public void guardar(Registro registro) {
        registros.add(registro);
    }

    public Registro buscarActivo(String identificador) {
        for (Registro r : registros) {
            // CAMBIO (encapsulamiento): se usan getters porque Registro ya no tiene campos públicos.
            if (r.getIdentificador().equals(identificador) && r.isActivo()) {
                return r;
            }
        }
        return null;
    }

    public int contarActivosPorTipo(String tipo) {
        int cantidad = 0;
        for (Registro r : registros) {
            if (r.getTipo().equals(tipo) && r.isActivo()) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public List<Registro> listar() {
        return registros;
    }
}
