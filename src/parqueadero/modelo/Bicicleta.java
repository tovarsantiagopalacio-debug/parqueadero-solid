package parqueadero.modelo;

/**
 * CAMBIO (LSP, guía 7): se eliminó el getPlaca() que lanzaba
 * la excepción de 'operación no soportada'. El código de ficha es ahora su identificador, igual que la
 * placa lo es para carros y motos.
 */
public class Bicicleta extends Vehiculo {

    public Bicicleta(String codigoFicha) {
        super(codigoFicha, "BICICLETA");
    }
}
