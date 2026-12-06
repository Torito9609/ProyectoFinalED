package edu.unal.planta.modelo;

/** Dónde está el camión de una fábrica (Entrega 3). */
public enum EstadoCamion {

    /** Estacionado en su fábrica, esperando que la bodega llegue al umbral. */
    EN_FABRICA,

    /** Lleva piezas hacia la ensambladora. */
    DE_IDA,

    /** Vuelve vacío a su fábrica. */
    DE_REGRESO
}
