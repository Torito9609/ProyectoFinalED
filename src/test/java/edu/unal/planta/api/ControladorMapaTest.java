package edu.unal.planta.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.unal.planta.servicio.ServicioSimulacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Prueba del endpoint del mapa. */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Mapa (API)")
class ControladorMapaTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ServicioSimulacion servicio;

    @BeforeEach
    void reiniciar() {
        servicio.reiniciar();
    }

    @Test
    @DisplayName("GET /api/mapa devuelve la cuadrícula, la ensambladora y las tres fábricas")
    void mapa() throws Exception {
        mvc.perform(get("/api/mapa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lado").value(5))
                .andExpect(jsonPath("$.nodoEnsambladora").value(12))
                .andExpect(jsonPath("$.calles.length()").value(40))
                .andExpect(jsonPath("$.calles[0].costo").value(2))
                .andExpect(jsonPath("$.fabricas.length()").value(3))
                .andExpect(jsonPath("$.fabricas[0].nodo").value(0))
                .andExpect(jsonPath("$.camiones.length()").value(3))
                .andExpect(jsonPath("$.camiones[0].estado").value("EN_FABRICA"));
    }
}
