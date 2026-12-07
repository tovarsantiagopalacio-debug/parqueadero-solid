package parqueadero.servicio;

/**
 * Abstracción de "avisar a un cliente", diseñada según lo que necesitan los servicios.
 *
 * CAMBIO (DIP, guía 9): los servicios creaban ellos mismos el NotificadorCorreo. Ahora dependen de esta
 * interfaz; mañana se puede avisar por SMS o WhatsApp sin tocar los servicios.
 */
public interface Notificador {

    void enviar(String destino, String asunto, String mensaje);
}
