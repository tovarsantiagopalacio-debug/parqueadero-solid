package parqueadero.modelo;

/**
 * Tipo de vehículo Camioneta: 1 cupo, $5.000 por hora o fracción.
 *
 * PARTE 3 (extensión): este tipo se agregó CREANDO esta clase y registrándola en Main. No se
 * modificó ningún método que ya funcionaba (Tarifario, servicios, caja, reportes): esa es la
 * prueba de que el diseño quedó abierto a la extensión (OCP).
 */
public class TipoCamioneta implements TipoVehiculo {

    @Override
    public String nombre() {
        return "CAMIONETA";
    }

    @Override
    public String etiquetaReporte() {
        return "Camionetas:";
    }

    @Override
    public int cupos() {
        return 1;
    }

    @Override
    public double tarifaPorHora() {
        return 5000;
    }
}
