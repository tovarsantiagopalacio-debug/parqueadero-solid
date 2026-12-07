package parqueadero.modelo;

/**
 * Plan de mensualidad: ya pagó el mes, así que cada salida cuesta 0 y el tiquete dice
 * "Mensualidad". Cumple el mismo contrato que los demás planes (no lanza excepciones).
 */
public class PlanMensualidad implements PlanCliente {

    @Override
    public double aplicar(double valorBase) {
        return 0;
    }

    @Override
    public String describirValor(String valorFormateado) {
        return "Mensualidad";
    }
}
