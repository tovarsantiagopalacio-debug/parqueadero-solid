package parqueadero.modelo;

/** Tipo de vehículo Carro: 2 cupos, $4000 por hora o fracción. */
public class TipoCarro implements TipoVehiculo {

    @Override
    public String nombre() {
        return "CARRO";
    }

    @Override
    public String etiquetaReporte() {
        return "Carros:";
    }

    @Override
    public int cupos() {
        return 2;
    }

    @Override
    public double tarifaPorHora() {
        return 4000;
    }
}
