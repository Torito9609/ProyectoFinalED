package edu.unal.planta.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

/** Pruebas de los endpoints de la ensambladora (E3-14). */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Ensambladora (API)")
class ControladorEnsambladoraTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ServicioSimulacion servicio;

    @BeforeEach
    void reiniciar() {
        servicio.reiniciar();
    }

    @Test
    @DisplayName("GET /api/ensambladora trae una línea vacía por compañía")
    void ensambladora() throws Exception {
        mvc.perform(get("/api/ensambladora"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nodo").value(12))
                .andExpect(jsonPath("$.lineas.length()").value(3))
                .andExpect(jsonPath("$.lineas[0].nombre").value("Planta Norte"))
                .andExpect(jsonPath("$.lineas[0].inventario.EJE").value(0))
                .andExpect(jsonPath("$.lineas[0].productoSeleccionado").isEmpty());
    }

    @Test
    @DisplayName("cambiar el producto de una línea; uno que no existe responde 400")
    void cambiarProducto() throws Exception {
        producto(1, "{\"producto\": \"MOTOR\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lineas[1].productoSeleccionado").value("MOTOR"))
                .andExpect(jsonPath("$.lineas[0].productoSeleccionado").isEmpty());
        producto(1, "{\"producto\": \"LAVADORA\"}").andExpect(status().isBadRequest());
        producto(99, "{\"producto\": \"MOTOR\"}").andExpect(status().isNotFound());
    }

    private ResultActions producto(int compania, String cuerpo) throws Exception {
        return mvc.perform(put("/api/companias/" + compania + "/ensamble/producto")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }
}
