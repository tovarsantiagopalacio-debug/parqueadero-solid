package parqueadero.modelo;

/**
 * Lo que VARÍA entre un carro, una moto, una bicicleta (y mañana una camioneta):
 * su nombre, su etiqueta en el reporte, sus cupos y su tarifa por hora.
 *
 * CAMBIO (OCP, guía 6): estos datos estaban repartidos en 4 condicionales por tipo
 * (una selección múltiple de cupos en registrarEntrada, un if de tarifa en registrarSalida y los contadores
 * por tipo en el reporte mensual). Agregar un tipo obligaba a EDITAR código que ya funcionaba.
 *
 * Ahora cada tipo es una clase que implementa esta interfaz. Un tipo nuevo es una clase nueva
 * y el resto del código (Tarifario, servicio, reportes) no se toca: abierto a la extensión,
 * cerrado a la modificación.
 */
public interface TipoVehiculo {

    /** Nombre que se imprime en tiquetes y con el que se cuentan los cupos (ej. "CARRO"). */
    String nombre();

    /** Etiqueta de la línea del reporte mensual (ej. "Carros:"). */
    String etiquetaReporte();

    /** Cantidad máxima de vehículos de este tipo al tiempo. */
    int cupos();

    /** Valor de cada hora o fracción. */
    double tarifaPorHora();
}
