package com.proyectomobiliario.melaminastock.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Convierte las dimensiones en metros de la aplicación a milímetros en MySQL. */
@Converter
public class MetrosAMilimetrosConverter implements AttributeConverter<Double, Double> {
    /**
     * Al guardar: pasa la medida de metros (como la escribe el usuario) a milímetros (como se guarda en MySQL).
     *
     * @param metros medida en metros, o null
     * @return medida en milímetros, o null
     */
    @Override
    public Double convertToDatabaseColumn(Double metros) {
        return metros == null ? null : metros * 1000.0;
    }

    /**
     * Al leer: pasa la medida guardada en milímetros a metros para mostrarla en la aplicación.
     *
     * @param milimetros medida en milímetros, o null
     * @return medida en metros, o null
     */
    @Override
    public Double convertToEntityAttribute(Double milimetros) {
        return milimetros == null ? null : milimetros / 1000.0;
    }
}
