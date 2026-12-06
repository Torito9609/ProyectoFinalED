package edu.unal.planta.api;

import edu.unal.planta.api.dto.EnsambladoraDto;
import edu.unal.planta.api.dto.ProductoSeleccionDto;
import edu.unal.planta.servicio.ServicioSimulacion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de la ensambladora (Entrega 3).
 *
 * @author Cristian Robayo
 * @author Kevin Toro
 */
@RestController
@RequestMapping("/api")
public class ControladorEnsambladora {

    private final ServicioSimulacion servicio;

    /**
     * Crea el controlador. Spring le pasa el servicio, que es único en la aplicación.
     *
     * @param servicio el servicio de simulación
     */
    public ControladorEnsambladora(ServicioSimulacion servicio) {
        this.servicio = servicio;
    }

    /**
     * {@code GET /api/ensambladora}: la línea de cada compañía.
     *
     * @return la foto de la ensambladora
     */
    @GetMapping("/ensambladora")
    public EnsambladoraDto ensambladora() {
        return servicio.ensambladora();
    }

    /**
     * {@code PUT /api/companias/{id}/ensamble/producto}: cambia el producto que arma la línea de la
     * compañía. No se deshace.
     *
     * @param id     id de la compañía
     * @param cuerpo el producto, o {@code null} para ninguno
     * @return la foto de la ensambladora después del cambio
     */
    @PutMapping("/companias/{id}/ensamble/producto")
    public EnsambladoraDto cambiarProducto(@PathVariable int id, @RequestBody ProductoSeleccionDto cuerpo) {
        return servicio.cambiarProducto(id, cuerpo.producto());
    }
}
