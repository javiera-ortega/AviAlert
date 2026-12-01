package com.avialert.galpones.model;

/** Regla de negocio: el estado del galpon se deriva de la temperatura (misma regla que la app). */
public enum EstadoGalpon {
    NORMAL, ADVERTENCIA, CRITICO;

    public static final double UMBRAL_ADVERTENCIA = 28.0;
    public static final double UMBRAL_CRITICO = 32.0;

    public static EstadoGalpon desdeTemperatura(double temperatura) {
        if (temperatura >= UMBRAL_CRITICO) return CRITICO;
        if (temperatura >= UMBRAL_ADVERTENCIA) return ADVERTENCIA;
        return NORMAL;
    }
}
