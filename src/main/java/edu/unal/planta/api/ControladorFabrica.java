package edu.unal.planta.api;

import edu.unal.planta.api.dto.CatalogoDto;
import edu.unal.planta.api.dto.CompraMaterialDto;
import edu.unal.planta.api.dto.EstadoPlantaDto;
import edu.unal.planta.api.dto.PiezaSeleccionDto;
import edu.unal.planta.api.dto.UmbralDto;
import edu.unal.planta.servicio.ServicioSimulacion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de la producción de una fábrica (Entrega 3): el catálogo, la pieza que fabrica, la
 * compra de material y el umbral del camión.
 *
 * @author Cristian Robayo
 * @author Kevin Toro
 */
@RestController
@RequestMapping("/api")
public class ControladorFabrica {

    private final ServicioSimulacion servicio;

    /**
     * Crea el controlador. Spring le pasa el servicio, que es único en la aplicación.
     *
     * @param servicio el servicio de simulación
     */
    public ControladorFabrica(ServicioSimulacion servicio) {
        this.servicio = servicio;
    }

    /**
     * {@code GET /api/catalogo}: materiales, piezas y productos.
     *
     * @return el catálogo
     */
    @GetMapping("/catalogo")
    public CatalogoDto catalogo() {
        return servicio.catalogo();
    }

    /**
     * {@code PUT /api/companias/{id}/pieza}: cambia la pieza que fabrica. Se puede deshacer.
     *
     * @param id     id de la compañía
     * @param cuerpo la pieza nueva, o {@code null} para ninguna
     * @return el estado de la compañía después de la acción
     */
    @PutMapping("/companias/{id}/pieza")
    public EstadoPlantaDto cambiarPieza(@PathVariable int id, @RequestBody PiezaSeleccionDto cuerpo) {
        return servicio.cambiarPieza(id, cuerpo.tipo());
    }

    /**
     * {@code POST /api/companias/{id}/materiales}: compra material. No se deshace.
     *
     * @param id     id de la compañía
     * @param cuerpo el material y la cantidad
     * @return el estado de la compañía después de la compra
     */
    @PostMapping("/companias/{id}/materiales")
    public EstadoPlantaDto comprarMaterial(@PathVariable int id, @RequestBody CompraMaterialDto cuerpo) {
        return servicio.comprarMaterial(id, cuerpo.material(), cuerpo.cantidad());
    }

    /**
     * {@code PUT /api/companias/{id}/camion/umbral}: cambia el umbral de envío del camión. No se
     * deshace.
     *
     * @param id     id de la compañía
     * @param cuerpo el umbral nuevo, de 0 a 10
     * @return el estado de la compañía después del cambio
     */
    @PutMapping("/companias/{id}/camion/umbral")
    public EstadoPlantaDto cambiarUmbral(@PathVariable int id, @RequestBody UmbralDto cuerpo) {
        return servicio.cambiarUmbralCamion(id, cuerpo.umbral());
    }
}
