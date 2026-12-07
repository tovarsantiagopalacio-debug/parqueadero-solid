package parqueadero.notificacion;

import parqueadero.servicio.Notificador;

/** CAMBIO (DIP, guía 9): implementa la abstracción Notificador definida por los servicios. */
public class NotificadorCorreo implements Notificador {

    @Override
    public void enviar(String destino, String asunto, String mensaje) {
        System.out.println("[CORREO] Para: " + destino + " | Asunto: " + asunto);
        System.out.println("         " + mensaje);
    }
}
