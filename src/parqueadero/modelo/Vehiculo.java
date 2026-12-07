package parqueadero.modelo;

/**
 * Un vehículo que entra al parqueadero.
 *
 * CAMBIO (LSP, guía 7): antes la promesa de Vehiculo era "todo vehículo tiene placa"
 * (getPlaca), pero Bicicleta no tenía placa y lanzaba la excepción de 'operación no soportada'.
 * Una subclase que no puede cumplir lo que promete su superclase no es sustituible.
 *
 * Ahora la promesa es la realmente común a los tres: todo vehículo tiene un
 * IDENTIFICADOR (la placa de un carro o una moto, la ficha de una bicicleta).
 * Así ya nadie necesita preguntar "¿es una bicicleta?" para pedirlo.
 */
public class Vehiculo {

    protected String identificador;
    protected String tipo;

    public Vehiculo(String identificador, String tipo) {
        this.identificador = identificador;
        this.tipo = tipo;
    }

    public String getIdentificador() {
        return identificador;
    }

    public String getTipo() {
        return tipo;
    }
}
