package edu.unal.planta.api.dto;

import edu.unal.planta.modelo.EventoVial;
import edu.unal.planta.modelo.Mapa;
import edu.unal.planta.modelo.Organizacion;
import java.util.ArrayList;
import java.util.List;

/**
 * Foto del mapa de la ciudad: el grafo de calles con sus costos de este momento, y dónde están
 * la ensambladora y las fábricas.
 *
 * <p>Los nodos no se listan: son los enteros de 0 a {@code lado² − 1}, y el nodo de la fila
 * {@code f} y la columna {@code c} es {@code f × lado + c}.</p>
 *
 * @param lado             intersecciones por lado de la cuadrícula
 * @param nodoEnsambladora intersección donde está la ensambladora
 * @param calles           todas las calles, por id
 * @param fabricas         la fábrica de cada compañía, por id de compañía
 * @param camiones         el camión de cada compañía, por id de compañía
 * @author Cristian Robayo
 * @author Kevin Toro
 */
public record MapaDto(int lado, int nodoEnsambladora, List<CalleDto> calles,
                      List<FabricaMapaDto> fabricas, List<CamionDto> camiones) {

    /**
     * Copia el estado del mapa.
     *
     * <p>Complejidad: O(E + e + c): las calles, los eventos activos y las compañías.</p>
     *
     * @param organizacion la organización, dueña del mapa
     * @return la foto, inmutable
     */
    public static MapaDto desde(Organizacion organizacion) {
        Mapa mapa = organizacion.mapa();
        int[] extra = new int[mapa.numeroCalles()];
        int[] ticks = new int[mapa.numeroCalles()];
        for (EventoVial evento : mapa.eventos()) {
            extra[evento.idCalle()] = evento.extra();
            ticks[evento.idCalle()] = evento.ticksRestantes();
        }
        List<CalleDto> calles = new ArrayList<>(mapa.numeroCalles());
        for (int id = 0; id < mapa.numeroCalles(); id++) {
            calles.add(new CalleDto(id, mapa.extremoA(id), mapa.extremoB(id), mapa.costo(id),
                    extra[id], ticks[id]));
        }
        List<FabricaMapaDto> fabricas = new ArrayList<>();
        List<CamionDto> camiones = new ArrayList<>();
        for (int id = 0; id < organizacion.companias().size(); id++) {
            fabricas.add(new FabricaMapaDto(id, organizacion.compania(id).nombre(),
                    mapa.nodoFabrica(id)));
            camiones.add(CamionDto.desde(id, organizacion.compania(id).camion()));
        }
        return new MapaDto(mapa.lado(), mapa.nodoEnsambladora(), List.copyOf(calles),
                List.copyOf(fabricas), List.copyOf(camiones));
    }
}
