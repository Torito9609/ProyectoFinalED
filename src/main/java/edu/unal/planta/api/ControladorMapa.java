package edu.unal.planta.api;

import edu.unal.planta.api.dto.MapaDto;
import edu.unal.planta.servicio.ServicioSimulacion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints del mapa de la ciudad (Entrega 3).
 *
 * @author Cristian Robayo
 * @author Kevin Toro
 */
@RestController
@RequestMapping("/api")
public class ControladorMapa {

    private final ServicioSimulacion servicio;

    /**
     * Crea el controlador. Spring le pasa el servicio, que es único en la aplicación.
     *
     * @param servicio el servicio de simulación
     */
    public ControladorMapa(ServicioSimulacion servicio) {
        this.servicio = servicio;
    }

    /**
     * {@code GET /api/mapa}: las calles con su costo y sus eventos de tráfico, la ensambladora y
     * las fábricas.
     *
     * @return la foto del mapa
     */
    @GetMapping("/mapa")
    public MapaDto mapa() {
        return servicio.mapa();
    }
}
