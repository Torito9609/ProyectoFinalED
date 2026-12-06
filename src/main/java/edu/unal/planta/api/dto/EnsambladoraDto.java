package edu.unal.planta.api.dto;

import edu.unal.planta.modelo.Organizacion;
import java.util.ArrayList;
import java.util.List;

/**
 * Foto de la ensambladora: dónde está en el mapa y la línea de cada compañía.
 *
 * @param nodo   intersección del mapa donde está
 * @param lineas una por compañía, en el orden de sus ids
 * @author Cristian Robayo
 * @author Kevin Toro
 */
public record EnsambladoraDto(int nodo, List<LineaEnsambleDto> lineas) {

    /**
     * Copia la ensambladora de la organización.
     *
     * @param organizacion la organización
     * @return la foto, inmutable
     */
    public static EnsambladoraDto desde(Organizacion organizacion) {
        List<LineaEnsambleDto> lineas = new ArrayList<>();
        for (int id = 0; id < organizacion.companias().size(); id++) {
            lineas.add(LineaEnsambleDto.desde(id, organizacion.compania(id).nombre(),
                    organizacion.ensambladora().linea(id)));
        }
        return new EnsambladoraDto(organizacion.mapa().nodoEnsambladora(), List.copyOf(lineas));
    }
}
