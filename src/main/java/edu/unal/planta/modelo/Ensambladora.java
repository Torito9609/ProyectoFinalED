package edu.unal.planta.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * La ensambladora de la ciudad (Entrega 3, sección 18): un solo edificio, en el nodo central del
 * mapa, con una {@link LineaEnsamble} por compañía.
 *
 * <p><strong>Estructura.</strong> Las líneas van en un {@code ArrayList} en el <strong>índice igual al
 * id de su compañía</strong>, como las compañías en la organización: encontrar la línea de una
 * compañía cuesta O(1). Las líneas se agregan al final al crear una compañía y no se eliminan.</p>
 *
 * <p>Cada línea es de su compañía: lo que vende entra a la caja de esa compañía, así que la economía
 * por compañía y la quiebra no cambian.</p>
 */
public final class Ensambladora {

    private final List<LineaEnsamble> lineas;

    /** Crea la ensambladora sin líneas. */
    Ensambladora() {
        this.lineas = new ArrayList<>();
    }

    /** Agrega la línea de una compañía nueva, al final. O(1) amortizado. */
    void agregarLinea() {
        lineas.add(new LineaEnsamble());
    }

    /**
     * Devuelve la línea de una compañía.
     *
     * @param idCompania id de la compañía
     * @return su línea
     */
    public LineaEnsamble linea(int idCompania) {
        return lineas.get(idCompania);
    }

    /** @return las líneas, en el orden de las compañías; no modificable */
    public List<LineaEnsamble> lineas() {
        return Collections.unmodifiableList(lineas);
    }

    /** Deja todas las líneas vacías. */
    void reiniciar() {
        for (LineaEnsamble linea : lineas) {
            linea.reiniciar();
        }
    }
}
