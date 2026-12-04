package com.proyectomobiliario.melaminastock.service;

/**
 * Excepción lanzada cuando una salida excede el stock disponible de un material.
 */
public class StockInsuficienteException extends RuntimeException {

    public StockInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
