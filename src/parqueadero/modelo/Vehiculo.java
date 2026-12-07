package parqueadero.modelo;

/**
 * Un vehículo que entra al parqueadero: un identificador (placa o ficha) y un tipo.
 *
 * CAMBIO (OCP, guía 6): antes el tipo era un String ("CARRO") y había una subclase por tipo
 * (Carro, Moto, Bicicleta) que solo fijaba ese String. Ahora el tipo es un objeto
 * TipoVehiculo que trae sus propias reglas, así que las subclases ya no hacen falta
 * (se eliminaron) y un tipo mal escrito deja de ser posible: antes "carro " fallaba al
 * ejecutar; ahora ni compila.
 */
public class Vehiculo {

    private final String identificador;
    private final TipoVehiculo tipo;

    public Vehiculo(String identificador, TipoVehiculo tipo) {
        this.identificador = identificador;
        this.tipo = tipo;
    }

    public String getIdentificador() {
        return identificador;
    }

    public TipoVehiculo getTipo() {
        return tipo;
    }
}
