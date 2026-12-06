package edu.unal.planta.modelo;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Catálogo de piezas que puede fabricar una fábrica (sección 18 de {@code CLAUDE.md}): qué
 * materiales gasta cada una y por qué máquinas pasa, en orden.
 *
 * <p><strong>Regla contra el bloqueo mutuo.</strong> Toda ruta visita los tipos de máquina en el
 * orden en que están declarados en {@link TipoMaquina}, sin repetir tipo. Así una pieza siempre
 * espera una máquina de un tipo "mayor" que la que ocupa, el grafo de espera no tiene ciclos y dos
 * piezas nunca se quedan esperándose entre sí. Una prueba revisa que el catálogo la cumple.</p>
 *
 * <p>Los valores no cambiaron en la calibración del commit E3-15: se ajustaron los precios de venta.</p>
 */
public enum TipoPieza {

    /** Pieza sencilla: se estampa en la prensa. */
    TORNILLO("Tornillo", Map.of(Material.METAL, 1),
            new Etapa(TipoMaquina.PRENSA, 10, 2)),

    /** Se mecaniza en el torno y se templa en el horno. */
    EJE("Eje", Map.of(Material.METAL, 2),
            new Etapa(TipoMaquina.TORNO, 60, 4),
            new Etapa(TipoMaquina.HORNO, 40, 3)),

    /** Se moldea con aire comprimido y se cura en el horno. */
    CARCASA("Carcasa", Map.of(Material.POLIMERO, 2),
            new Etapa(TipoMaquina.COMPRESOR, 50, 3),
            new Etapa(TipoMaquina.HORNO, 40, 3)),

    /** El robot suelda los componentes sobre la placa. */
    PLACA("Placa", Map.of(Material.ELECTRONICO, 1, Material.POLIMERO, 1),
            new Etapa(TipoMaquina.ROBOT, 70, 4)),

    /** Se estampa, se mecaniza y se prueba en la bomba. */
    ROTOR("Rotor", Map.of(Material.METAL, 2, Material.ELECTRONICO, 1),
            new Etapa(TipoMaquina.PRENSA, 80, 3),
            new Etapa(TipoMaquina.TORNO, 70, 4),
            new Etapa(TipoMaquina.BOMBA, 50, 3));

    private final String descripcion;
    private final Map<Material, Integer> materiales;
    private final List<Etapa> ruta;

    TipoPieza(String descripcion, Map<Material, Integer> materiales, Etapa... ruta) {
        this.descripcion = descripcion;
        this.materiales = Collections.unmodifiableMap(new EnumMap<>(materiales));
        this.ruta = List.of(ruta);
    }

    /** @return nombre legible, por ejemplo {@code "Carcasa"} */
    public String descripcion() {
        return descripcion;
    }

    /**
     * Devuelve cuánto gasta de cada material. Es un {@code EnumMap}: un arreglo indexado por el
     * ordinal del material, que se recorre en el orden del enum.
     *
     * @return materiales y cantidades, no modificable
     */
    public Map<Material, Integer> materiales() {
        return materiales;
    }

    /** @return las etapas, en el orden en que la pieza las recorre; no modificable */
    public List<Etapa> ruta() {
        return ruta;
    }
}
