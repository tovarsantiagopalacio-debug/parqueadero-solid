package parqueadero.modelo;

/** Plan de estudiante: 10 % de descuento sobre la tarifa. */
public class PlanEstudiante implements PlanCliente {

    @Override
    public double aplicar(double valorBase) {
        return valorBase - (valorBase * 0.10);
    }

    @Override
    public String describirValor(String valorFormateado) {
        return valorFormateado;
    }
}
