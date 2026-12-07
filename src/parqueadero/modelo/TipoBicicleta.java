package parqueadero.modelo;

/** Tipo de vehículo Bicicleta: 5 cupos, $500 por hora o fracción. */
public class TipoBicicleta implements TipoVehiculo {

    @Override
    public String nombre() {
        return "BICICLETA";
    }

    @Override
    public String etiquetaReporte() {
        return "Bicicletas:";
    }

    @Override
    public int cupos() {
        return 5;
    }

    @Override
    public double tarifaPorHora() {
        return 500;
    }
}
