package edu.unal.planta.modelo;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Catálogo de productos que arma la ensambladora con las piezas que le llegan (sección 18 de
 * {@code CLAUDE.md}). Un producto de 0 ticks se vende en el mismo tick: así funciona la venta
 * directa de una pieza.
 *
 * <p>Los precios se calibraron en el commit E3-15 jugando partidas con
 * {@code herramientas/Calibracion.java}: los tornillos apenas empatan, y lo complejo paga más (el motor
 * deja más que el ventilador). Antes: 2.000, 20.000 y 40.000.</p>
 */
public enum TipoProducto {

    /** Venta directa: un tornillo se vende como está. */
    TORNILLOS_AL_DETAL("Tornillos al detal", Map.of(TipoPieza.TORNILLO, 1), 0, 2_500),

    /** Carcasa, eje y placa. */
    VENTILADOR("Ventilador", Map.of(TipoPieza.CARCASA, 1, TipoPieza.EJE, 1, TipoPieza.PLACA, 1),
            3, 30_000),

    /** Rotor, eje, carcasa y placa. */
    MOTOR("Motor", Map.of(TipoPieza.ROTOR, 1, TipoPieza.EJE, 1, TipoPieza.CARCASA, 1,
            TipoPieza.PLACA, 1), 5, 60_000);

    private final String descripcion;
    private final Map<TipoPieza, Integer> piezas;
    private final int ticks;
    private final long precio;

    TipoProducto(String descripcion, Map<TipoPieza, Integer> piezas, int ticks, long precio) {
        this.descripcion = descripcion;
        this.piezas = Collections.unmodifiableMap(new EnumMap<>(piezas));
        this.ticks = ticks;
        this.precio = precio;
    }

    /** @return nombre legible, por ejemplo {@code "Ventilador"} */
    public String descripcion() {
        return descripcion;
    }

    /** @return piezas que gasta y cuántas de cada una; un {@code EnumMap} no modificable */
    public Map<TipoPieza, Integer> piezas() {
        return piezas;
    }

    /** @return ticks que tarda en armarse; 0 si se vende en el mismo tick */
    public int ticks() {
        return ticks;
    }

    /** @return precio de venta */
    public long precio() {
        return precio;
    }
}
