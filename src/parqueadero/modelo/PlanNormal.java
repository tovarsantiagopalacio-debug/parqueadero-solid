package parqueadero.modelo;

/** Plan sin descuentos: paga la tarifa completa. */
public class PlanNormal implements PlanCliente {

    @Override
    public double aplicar(double valorBase) {
        return valorBase;
    }

    @Override
    public String describirValor(String valorFormateado) {
        return valorFormateado;
    }
}
