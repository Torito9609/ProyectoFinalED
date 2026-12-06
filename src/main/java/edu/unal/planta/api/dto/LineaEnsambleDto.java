package edu.unal.planta.api.dto;

import edu.unal.planta.modelo.LineaEnsamble;
import java.util.Map;

/**
 * La línea de una compañía en la ensambladora.
 *
 * @param idCompania           id de la compañía
 * @param nombre               nombre de la compañía
 * @param inventario           piezas recibidas de cada tipo, en el orden del catálogo
 * @param productoSeleccionado producto que arma, o {@code null}
 * @param enCurso              producto que está armando, o {@code null} si la estación está libre
 * @param ticksRestantes       ticks que le faltan al producto en curso
 * @param vendidos             productos vendidos de cada tipo en la partida
 * @author Cristian Robayo
 * @author Kevin Toro
 */
public record LineaEnsambleDto(int idCompania, String nombre, Map<String, Integer> inventario,
                               String productoSeleccionado, String enCurso, int ticksRestantes,
                               Map<String, Integer> vendidos) {

    /**
     * Copia una línea del modelo.
     *
     * @param idCompania id de la compañía
     * @param nombre     nombre de la compañía
     * @param linea      la línea
     * @return la copia
     */
    public static LineaEnsambleDto desde(int idCompania, String nombre, LineaEnsamble linea) {
        return new LineaEnsambleDto(idCompania, nombre, CatalogoDto.porNombre(linea.inventario()),
                linea.productoSeleccionado() == null ? null : linea.productoSeleccionado().name(),
                linea.enCurso() == null ? null : linea.enCurso().name(), linea.ticksRestantes(),
                CatalogoDto.porNombre(linea.vendidos()));
    }
}
