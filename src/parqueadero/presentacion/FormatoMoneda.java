package parqueadero.presentacion;

import java.util.Locale;

/**
 * Da formato de pesos colombianos: 12000 -> "$12.000".
 *
 * CAMBIO (DRY, guía 3): la expresión
 * {@code String.format(Locale.ROOT, "$%,.0f", x).replace(',', '.')} estaba copiada 7 veces
 * en ParqueaderoService (olor: código duplicado). Ahora la regla vive en un solo lugar.
 */
public final class FormatoMoneda {

    private FormatoMoneda() {
    }

    public static String pesos(double valor) {
        return String.format(Locale.ROOT, "$%,.0f", valor).replace(',', '.');
    }
}
