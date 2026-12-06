package edu.unal.planta.api.dto;

import edu.unal.planta.modelo.ConfiguracionPlanta;
import edu.unal.planta.modelo.Etapa;
import edu.unal.planta.modelo.Material;
import edu.unal.planta.modelo.TipoPieza;
import edu.unal.planta.modelo.TipoProducto;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Catálogo de la Entrega 3: materiales con su precio, piezas con su receta y su ruta de máquinas,
 * y productos con sus piezas y su precio. No cambia durante la partida.
 *
 * @param materiales   materiales que se compran
 * @param piezas       piezas que fabrica una fábrica
 * @param productos    productos que arma la ensambladora
 * @param topeMaterial unidades máximas de cada material en el almacén
 * @param topeBodega   piezas máximas en la bodega
 * @author Cristian Robayo
 * @author Kevin Toro
 */
public record CatalogoDto(List<MaterialDto> materiales, List<PiezaDto> piezas,
                          List<ProductoDto> productos, int topeMaterial, int topeBodega) {

    /**
     * Un material.
     *
     * @param codigo      código para la API, por ejemplo {@code METAL}
     * @param descripcion nombre para mostrar
     * @param precio      precio de una unidad
     */
    public record MaterialDto(String codigo, String descripcion, long precio) {
    }

    /**
     * Una etapa de la ruta de una pieza.
     *
     * @param tipoMaquina tipo de máquina, por ejemplo {@code TORNO}
     * @param carga       carga de la máquina durante la etapa
     * @param ticks       ticks que tarda
     */
    public record EtapaDto(String tipoMaquina, int carga, int ticks) {
    }

    /**
     * Una pieza.
     *
     * @param codigo      código para la API, por ejemplo {@code EJE}
     * @param descripcion nombre para mostrar
     * @param materiales  material y cantidad que gasta
     * @param ruta        etapas en orden
     */
    public record PiezaDto(String codigo, String descripcion, Map<String, Integer> materiales,
                           List<EtapaDto> ruta) {
    }

    /**
     * Un producto.
     *
     * @param codigo      código para la API, por ejemplo {@code MOTOR}
     * @param descripcion nombre para mostrar
     * @param piezas      pieza y cantidad que gasta
     * @param ticks       ticks de ensamble; 0 si se vende en el mismo tick
     * @param precio      precio de venta
     */
    public record ProductoDto(String codigo, String descripcion, Map<String, Integer> piezas,
                              int ticks, long precio) {
    }

    /**
     * Copia el catálogo de los enumerados del modelo.
     *
     * @return el catálogo, inmutable
     */
    public static CatalogoDto crear() {
        List<MaterialDto> materiales = Arrays.stream(Material.values())
                .map(m -> new MaterialDto(m.name(), m.descripcion(), m.precio())).toList();
        List<PiezaDto> piezas = Arrays.stream(TipoPieza.values())
                .map(p -> new PiezaDto(p.name(), p.descripcion(), porNombre(p.materiales()),
                        p.ruta().stream().map(CatalogoDto::etapa).toList()))
                .toList();
        List<ProductoDto> productos = Arrays.stream(TipoProducto.values())
                .map(p -> new ProductoDto(p.name(), p.descripcion(), porNombre(p.piezas()), p.ticks(),
                        p.precio()))
                .toList();
        return new CatalogoDto(materiales, piezas, productos, ConfiguracionPlanta.TOPE_MATERIAL,
                ConfiguracionPlanta.TOPE_BODEGA);
    }

    private static EtapaDto etapa(Etapa etapa) {
        return new EtapaDto(etapa.tipoMaquina().name(), etapa.carga(), etapa.ticks());
    }

    /** Pasa un mapa con claves de enumerado a uno con sus nombres, en el mismo orden. */
    static <E extends Enum<E>> Map<String, Integer> porNombre(Map<E, Integer> mapa) {
        Map<String, Integer> copia = new LinkedHashMap<>();
        mapa.forEach((clave, valor) -> copia.put(clave.name(), valor));
        return Collections.unmodifiableMap(copia);
    }
}
