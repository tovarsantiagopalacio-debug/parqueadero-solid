package parqueadero.modelo;

/** Tipo de vehículo Moto: 3 cupos, $2000 por hora o fracción. */
public class TipoMoto implements TipoVehiculo {

    @Override
    public String nombre() {
        return "MOTO";
    }

    @Override
    public String etiquetaReporte() {
        return "Motos:";
    }

    @Override
    public int cupos() {
        return 3;
    }

    @Override
    public double tarifaPorHora() {
        return 2000;
    }
}
