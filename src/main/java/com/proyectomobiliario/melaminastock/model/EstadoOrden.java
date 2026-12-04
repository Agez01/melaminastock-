package com.proyectomobiliario.melaminastock.model;

/**
 * Estados por los que pasa una orden de trabajo del taller.
 * Solo una orden EN_PROCESO puede recibir salidas de material y registrar retazos,
 * porque es la única que está en fabricación.
 */
public enum EstadoOrden {

    /** La orden fue registrada, pero todavía no empieza su fabricación. */
    PENDIENTE("Pendiente"),

    /** La orden está en fabricación: acepta salidas de material y retazos. */
    EN_PROCESO("En proceso"),

    /** La orden se entregó o se cerró; ya no acepta movimientos. */
    TERMINADA("Terminada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * Devuelve el nombre del estado tal como se muestra en las pantallas.
     *
     * @return texto legible del estado, por ejemplo "En proceso"
     */
    public String getEtiqueta() {
        return etiqueta;
    }
}
