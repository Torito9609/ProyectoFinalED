package edu.unal.planta.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.unal.planta.servicio.ServicioSimulacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Pruebas de los endpoints de la producción de una fábrica (E3-12). */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Fábrica (API)")
class ControladorFabricaTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ServicioSimulacion servicio;

    @BeforeEach
    void reiniciar() {
        servicio.reiniciar();
    }

    @Test
    @DisplayName("GET /api/catalogo trae los materiales, las piezas con su ruta y los productos")
    void catalogo() throws Exception {
        mvc.perform(get("/api/catalogo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.materiales.length()").value(3))
                .andExpect(jsonPath("$.piezas.length()").value(5))
                .andExpect(jsonPath("$.piezas[1].codigo").value("EJE"))
                .andExpect(jsonPath("$.piezas[1].ruta[0].tipoMaquina").value("TORNO"))
                .andExpect(jsonPath("$.productos.length()").value(3));
    }

    @Test
    @DisplayName("cambiar la pieza la deja seleccionada y la apila en la pila de deshacer")
    void cambiarPieza() throws Exception {
        pieza("{\"tipo\": \"EJE\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.piezaSeleccionada").value("EJE"))
                .andExpect(jsonPath("$.pilaDeshacer[0]").value("Pieza: ninguna → Eje"));
        pieza("{\"tipo\": \"ENGRANAJE\"}").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("comprar material lo suma al almacén; pasarse del tope responde 409")
    void comprarMaterial() throws Exception {
        comprar("{\"material\": \"METAL\", \"cantidad\": 10}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.almacen.METAL").value(30));
        comprar("{\"material\": \"METAL\", \"cantidad\": 21}").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("cambiar el umbral del camión; fuera de 0 a 10 responde 400")
    void umbralDelCamion() throws Exception {
        mvc.perform(put("/api/companias/0/camion/umbral")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"umbral\": 3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.camion.umbral").value(3))
                .andExpect(jsonPath("$.camion.estado").value("EN_FABRICA"));
        mvc.perform(put("/api/companias/0/camion/umbral")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"umbral\": 11}"))
                .andExpect(status().isBadRequest());
    }

    private ResultActions pieza(String cuerpo) throws Exception {
        return mvc.perform(put("/api/companias/0/pieza")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private ResultActions comprar(String cuerpo) throws Exception {
        return mvc.perform(post("/api/companias/0/materiales")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }
}
