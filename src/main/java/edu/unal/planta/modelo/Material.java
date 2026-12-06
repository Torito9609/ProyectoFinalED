package edu.unal.planta.modelo;

/**
 * Materiales que una fábrica compra para hacer piezas (sección 18 de {@code CLAUDE.md}).
 *
 * <p>Los precios no cambiaron en la calibración del commit E3-15: se ajustaron los de venta.</p>
 */
public enum Material {

    /** Barras y láminas de acero. */
    METAL("Metal", 1_000),

    /** Plástico para carcasas y aislantes. */
    POLIMERO("Polímero", 800),

    /** Componentes electrónicos. */
    ELECTRONICO("Electrónico", 3_000);

    private final String descripcion;
    private final long precio;

    Material(String descripcion, long precio) {
        this.descripcion = descripcion;
        this.precio = precio;
    }

    /** @return nombre legible, por ejemplo {@code "Polímero"} */
    public String descripcion() {
        return descripcion;
    }

    /** @return precio de una unidad */
    public long precio() {
        return precio;
    }
}
