package com.proyectomobiliario.melaminastock.service;

/**
 * Se lanza cuando se intenta registrar una salida o un retazo con una orden de trabajo
 * que no está EN_PROCESO (pendiente o terminada). El controlador la convierte en un mensaje de error.
 */
public class OrdenNoDisponibleException extends RuntimeException {

    /**
     * Crea la excepción con el mensaje que verá el usuario.
     *
     * @param mensaje explicación del motivo del rechazo
     */
    public OrdenNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
