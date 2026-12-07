package parqueadero.modelo;

/**
 * Un cliente del parqueadero.
 *
 * CAMBIO (LSP + composición, guías 4 y 7): el boolean "estudiante" y la subclase
 * ClienteMensualidad se reemplazaron por un PlanCliente (la regla de cobro del cliente).
 * pagar() ahora siempre funciona: para un plan de mensualidad se llama con valor 0 y no
 * suma nada, así que no hace falta ningún caso especial.
 */
public class Cliente {

    private final String nombre;
    private final String correo;
    private final PlanCliente plan;
    private double totalPagado;

    public Cliente(String nombre, String correo, PlanCliente plan) {
        this.nombre = nombre;
        this.correo = correo;
        this.plan = plan;
    }

    public void pagar(double valor) {
        totalPagado = totalPagado + valor;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public PlanCliente getPlan() {
        return plan;
    }

    public double getTotalPagado() {
        return totalPagado;
    }
}
