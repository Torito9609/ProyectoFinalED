package edu.unal.planta.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.unal.planta.modelo.comandos.PararOArrancarMaquina;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de {@link Organizacion}: semillas derivadas reproducibles y ranking global consistente.
 */
@DisplayName("Organizacion")
class OrganizacionTest {

    private static final long SEMILLA_MAESTRA = 7L;
    private static final int TICKS = 300;

    /** Ticks para que varias máquinas superen el umbral de overhaul. */
    private static final int TICKS_OVERHAUL = 700;

    @Test
    @DisplayName("la misma semilla maestra repite la simulación, y cada compañía tiene la suya")
    void mismaSemillaMismoResultado() {
        Organizacion primera = new Organizacion(SEMILLA_MAESTRA);
        Organizacion segunda = new Organizacion(SEMILLA_MAESTRA);
        for (int i = 0; i < TICKS; i++) {
            primera.tick();
            segunda.tick();
        }

        assertEquals(TICKS, primera.tickActual());
        int companias = primera.companias().size();
        for (int id = 0; id < companias; id++) {
            assertEquals(primera.compania(id).bitacora(), segunda.compania(id).bitacora(),
                    "la compañía " + id + " debe repetirse igual con la misma semilla maestra");
        }
        assertNotEquals(primera.compania(0).bitacora(), primera.compania(1).bitacora(),
                "las semillas derivadas deben ser distintas, así que las compañías no se repiten entre sí");
    }

    @Test
    @DisplayName("la misma etiqueta se puede crear en otra compañía, y entra al ranking global")
    void etiquetaUnicaSoloDentroDeLaCompania() {
        Organizacion organizacion = new Organizacion(SEMILLA_MAESTRA);
        Planta norte = organizacion.compania(0);
        Planta centro = organizacion.compania(1);

        Maquina nueva = centro.crearMaquina(TipoMaquina.PRENSA, "PRENSA-02");
        Maquina otra = norte.crearMaquina(TipoMaquina.PRENSA, "PRENSA-02");

        assertEquals(1, nueva.idCompania());
        assertEquals(0, otra.idCompania());
        assertTrue(organizacion.rankingGlobal().contains(nueva));
        assertTrue(organizacion.rankingGlobal().contains(otra));
        assertEquals(20, organizacion.rankingGlobal().size());
    }

    @Test
    @DisplayName("las solicitudes de overhaul salen por puntaje, sin importar el orden en que se aprueban")
    void overhaulsSalenPorPuntaje() {
        Organizacion organizacion = organizacionCargada();
        for (int i = 0; i < TICKS_OVERHAUL; i++) {
            organizacion.tick();
        }
        List<Maquina> candidatas =
                organizacion.rankingGlobalConPuntajeMinimo(ConfiguracionPlanta.UMBRAL_OVERHAUL);
        assertTrue(candidatas.size() >= 3, "debe haber al menos tres máquinas sobre el umbral");

        List<Maquina> aprobadas = new ArrayList<>(candidatas.subList(0, 3));
        Collections.reverse(aprobadas);
        for (Maquina maquina : aprobadas) {
            organizacion.aprobarOverhaul(maquina.idCompania(), maquina.indice());
        }

        List<Integer> puntajes = organizacion.solicitudesEnOrdenDeSalida().stream()
                .map(SolicitudOverhaul::puntajeCongelado).toList();
        List<Integer> esperados = candidatas.subList(0, 3).stream()
                .map(Maquina::puntajeFallos).toList();
        assertEquals(esperados, puntajes, "se aprobaron de menor a mayor y salen de mayor a menor");
        assertEquals(puntajes.get(0), organizacion.siguienteOverhaul().orElseThrow().puntajeCongelado());
    }

    @Test
    @DisplayName("se rechaza una solicitud repetida o sin recomendación, y reiniciar vacía el montículo")
    void overhaulRechazadoYReinicio() {
        Organizacion organizacion = organizacionCargada();
        assertThrows(IllegalStateException.class, () -> organizacion.aprobarOverhaul(0, 0),
                "en el tick 0 ninguna máquina tiene recomendación");
        for (int i = 0; i < TICKS_OVERHAUL; i++) {
            organizacion.tick();
        }
        Maquina peor = organizacion.rankingGlobal().get(0);
        organizacion.aprobarOverhaul(peor.idCompania(), peor.indice());

        assertThrows(IllegalStateException.class,
                () -> organizacion.aprobarOverhaul(peor.idCompania(), peor.indice()));

        organizacion.reiniciar();
        assertTrue(organizacion.siguienteOverhaul().isEmpty());
        assertFalse(peor.overhaulPendiente());
        assertEquals(organizacion.tecnicosExternos().size(), organizacion.tecnicosExternosLibres().size());
    }

    @Test
    @DisplayName("el overhaul no usa técnicos internos, cobra, y la máquina vuelve con puntaje 0 y reinsertada")
    void cicloDelOverhaul() {
        Organizacion organizacion = organizacionEnManual();
        Planta compania = organizacion.compania(0);
        Maquina maquina = llevarAlUmbral(organizacion, compania, 0);
        int internosLibres = compania.totalTecnicosLibres();
        long caja = compania.caja();

        organizacion.aprobarOverhaul(maquina.idCompania(), maquina.indice());
        organizacion.tick();
        assertTrue(organizacion.siguienteOverhaul().isPresent(), "en manual el tick no despacha");

        long cajaAntes = compania.caja();
        assertTrue(organizacion.asignarSiguienteOverhaul(), "el botón sí");
        assertEquals(EstadoMaquina.EN_OVERHAUL, maquina.estado());
        assertEquals(internosLibres, compania.totalTecnicosLibres(), "no usa técnicos internos");
        assertEquals(cajaAntes - ConfiguracionPlanta.COSTO_OVERHAUL, compania.caja());
        assertTrue(caja > compania.caja());

        for (int i = 0; i < ConfiguracionPlanta.DURACION_OVERHAUL; i++) {
            organizacion.tick();
        }
        assertEquals(EstadoMaquina.OPERANDO, maquina.estado());
        assertEquals(0, maquina.puntajeFallos());
        assertEquals(1, maquina.numeroOverhauls());
        assertEquals(0, maquina.ticksDesdeMantenimiento(), "el overhaul es un servicio completo");
        assertEquals(ordenarTodas(organizacion), organizacion.rankingGlobal(),
                "la máquina salió y volvió a entrar al ranking con su clave nueva");
        assertEquals(organizacion.tecnicosExternos().size(), organizacion.tecnicosExternosLibres().size());
    }

    @Test
    @DisplayName("regla de la cima: si la máquina de la cima no está libre, el camión espera")
    void reglaDeLaCima() {
        Organizacion organizacion = organizacionEnManual();
        Planta compania = organizacion.compania(0);
        Maquina cima = llevarAlUmbral(organizacion, compania, 0);
        Maquina segunda = llevarAlUmbral(organizacion, compania, 1);
        organizacion.aprobarOverhaul(cima.idCompania(), cima.indice());
        organizacion.aprobarOverhaul(segunda.idCompania(), segunda.indice());

        organizacion.compania(cima.idCompania()).inyectarFallo(cima.indice(), 0, Magnitud.SEVERA);
        organizacion.tick();
        assertTrue(cima.alarmaActiva());

        assertFalse(organizacion.asignarSiguienteOverhaul());
        assertEquals(EstadoMaquina.OPERANDO, segunda.estado(), "no se salta a la segunda solicitud");
        assertEquals("Tick " + organizacion.tickActual() + ": El camión espera: " + cima.etiqueta()
                + " no está libre", organizacion.compania(cima.idCompania()).bitacora().getLast());
    }

    @Test
    @DisplayName("el reemplazo pone una máquina nueva en el mismo índice, en los rankings y cobra")
    void reemplazoDeMaquina() {
        Organizacion organizacion = organizacionEnManual();
        Planta compania = organizacion.compania(0);
        Maquina vieja = llevarAReemplazo(organizacion, compania, 0);
        long caja = compania.caja();

        Maquina nueva = compania.reemplazarMaquina(0);

        assertSame(nueva, compania.maquina(0), "la nueva ocupa el mismo índice");
        assertNotSame(vieja, nueva);
        assertEquals(vieja.etiqueta(), nueva.etiqueta());
        assertEquals(vieja.tipo(), nueva.tipo());
        assertEquals(0, nueva.puntajeFallos());
        assertEquals(0, nueva.numeroOverhauls());
        assertEquals(Recomendacion.NINGUNA, nueva.recomendacion());
        assertEquals(caja - ConfiguracionPlanta.COSTO_REEMPLAZO, compania.caja());
        assertEquals(ordenarTodas(organizacion), organizacion.rankingGlobal(),
                "la vieja salió de los rankings y la nueva entró");
        assertEquals(compania.inventario().size(), compania.rankingFallos().size());
    }

    @Test
    @DisplayName("el reemplazo se rechaza sin recomendación de reemplazo o si la máquina no está libre")
    void reemplazoRechazado() {
        Organizacion organizacion = organizacionEnManual();
        Planta compania = organizacion.compania(0);
        assertThrows(IllegalStateException.class, () -> compania.reemplazarMaquina(1), "sin recomendación");
        llevarAlUmbral(organizacion, compania, 1);
        assertEquals(Recomendacion.OVERHAUL, compania.maquina(1).recomendacion());
        assertThrows(IllegalStateException.class, () -> compania.reemplazarMaquina(1), "pide overhaul");

        Maquina maquina = llevarAReemplazo(organizacion, compania, 0);
        compania.inyectarFallo(0, 0, Magnitud.SEVERA);
        organizacion.tick();
        assertTrue(maquina.alarmaActiva());
        assertThrows(IllegalStateException.class, () -> compania.reemplazarMaquina(0), "en alarma");
        assertSame(maquina, compania.maquina(0));
    }

    @Test
    @DisplayName("lo que espera de la máquina vieja se descarta: el comando de la pila y la solicitud del montículo")
    void reemplazoDescartaLoPendiente() {
        Organizacion organizacion = organizacionEnManual();
        Planta compania = organizacion.compania(0);
        Maquina vieja = llevarAReemplazo(organizacion, compania, 0);
        organizacion.aprobarOverhaul(0, 0);
        compania.ejecutar(new PararOArrancarMaquina(vieja));

        Maquina nueva = compania.reemplazarMaquina(0);

        compania.deshacer();
        assertEquals(EstadoMaquina.OPERANDO, nueva.estado(), "deshacer no toca la máquina nueva");
        assertEquals("Tick " + organizacion.tickActual() + ": Descartado, la máquina fue reemplazada: "
                + "Parar " + vieja.etiqueta(), compania.bitacora().getLast());

        assertFalse(organizacion.asignarSiguienteOverhaul());
        assertTrue(organizacion.siguienteOverhaul().isEmpty(), "la solicitud vieja salió por la cima");
        assertEquals(EstadoMaquina.OPERANDO, nueva.estado());
        assertEquals("Tick " + organizacion.tickActual() + ": Overhaul de " + vieja.etiqueta()
                + " descartado: la máquina fue reemplazada", compania.bitacora().getLast());
    }

    @Test
    @DisplayName("historial: total y pico de una ventana, por compañía y global")
    void historialPorVentana() {
        Organizacion organizacion = organizacionCargada();
        Planta compania = organizacion.compania(0);
        long[] fallosCompania = new long[TICKS];
        long[] costoCompania = new long[TICKS];
        long[] fallosGlobal = new long[TICKS];
        long[] costoGlobal = new long[TICKS];
        for (int t = 0; t < TICKS; t++) {
            int puntajeAntes = sumaPuntajes(compania);
            long costosAntes = compania.costos();
            int puntajeGlobalAntes = sumaPuntajes(organizacion);
            long costosGlobalAntes = sumaCostos(organizacion);
            organizacion.tick();
            fallosCompania[t] = sumaPuntajes(compania) - puntajeAntes;
            costoCompania[t] = compania.costos() - costosAntes;
            fallosGlobal[t] = sumaPuntajes(organizacion) - puntajeGlobalAntes;
            costoGlobal[t] = sumaCostos(organizacion) - costosGlobalAntes;
        }

        int desde = 50;
        int hasta = 249;
        assertEquals(new ResumenHistorial(suma(fallosCompania, desde, hasta), (int) pico(fallosCompania, desde, hasta),
                        suma(costoCompania, desde, hasta), (int) pico(costoCompania, desde, hasta)),
                compania.historial(desde, hasta));
        assertEquals(new ResumenHistorial(suma(fallosGlobal, desde, hasta), (int) pico(fallosGlobal, desde, hasta),
                        suma(costoGlobal, desde, hasta), (int) pico(costoGlobal, desde, hasta)),
                organizacion.historial(desde, hasta));
        assertEquals(sumaPuntajes(organizacion), organizacion.historial(0, TICKS - 1).totalFallos(),
                "sin overhauls, el total de la partida es la suma de los puntajes");
        assertTrue(organizacion.historial(desde, hasta).picoFallos() > 0);
    }

    @Test
    @DisplayName("historial: un reemplazo hecho entre ticks cuenta en el tick siguiente, y reiniciar lo borra")
    void historialConReemplazoYReinicio() {
        Organizacion organizacion = organizacionEnManual();
        Planta compania = organizacion.compania(0);
        llevarAReemplazo(organizacion, compania, 0);
        int tick = organizacion.tickActual();

        compania.reemplazarMaquina(0);
        organizacion.tick();

        assertEquals(ConfiguracionPlanta.COSTO_REEMPLAZO, compania.historial(tick, tick).totalCosto());
        assertEquals(ConfiguracionPlanta.COSTO_REEMPLAZO, organizacion.historial(tick, tick).picoCosto());

        organizacion.reiniciar();
        int ultimo = ConfiguracionPlanta.DURACION_PARTIDA - 1;
        assertEquals(new ResumenHistorial(0, 0, 0, 0), organizacion.historial(0, ultimo));
        assertEquals(new ResumenHistorial(0, 0, 0, 0), compania.historial(0, ultimo));
    }

    private static int sumaPuntajes(Planta compania) {
        return compania.inventario().stream().mapToInt(Maquina::puntajeFallos).sum();
    }

    private static int sumaPuntajes(Organizacion organizacion) {
        return organizacion.companias().stream().mapToInt(OrganizacionTest::sumaPuntajes).sum();
    }

    private static long sumaCostos(Organizacion organizacion) {
        return organizacion.companias().stream().mapToLong(Planta::costos).sum();
    }

    private static long suma(long[] valores, int desde, int hasta) {
        long total = 0;
        for (int t = desde; t <= hasta; t++) {
            total += valores[t];
        }
        return total;
    }

    private static long pico(long[] valores, int desde, int hasta) {
        long maximo = 0;
        for (int t = desde; t <= hasta; t++) {
            maximo = Math.max(maximo, valores[t]);
        }
        return maximo;
    }

    /**
     * Lleva una máquina hasta la recomendación de reemplazo: al umbral, un overhaul completo y otra
     * vez al umbral. Al terminar, la máquina queda operando y libre.
     */
    private static Maquina llevarAReemplazo(Organizacion organizacion, Planta compania, int indice) {
        Maquina maquina = llevarAlUmbral(organizacion, compania, indice);
        organizacion.aprobarOverhaul(maquina.idCompania(), maquina.indice());
        organizacion.asignarSiguienteOverhaul();
        while (maquina.estado() == EstadoMaquina.EN_OVERHAUL) {
            organizacion.tick();
        }
        llevarAlUmbral(organizacion, compania, indice);
        assertEquals(Recomendacion.REEMPLAZO, maquina.recomendacion());
        return maquina;
    }

    /**
     * Una organización con todas sus máquinas en carga 80, como si cada una tuviera una pieza: así
     * aparecen fallos al azar. Desde la Entrega 3 una máquina sin pieza tiene carga 0 y no falla.
     *
     * <p>Como estas pruebas no venden productos, cada compañía recibe además caja de sobra para
     * pagar la mano de obra de cientos de ticks sin quebrar: lo que se prueba son los rankings y
     * los overhauls, no la economía.</p>
     */
    private static Organizacion organizacionCargada() {
        Organizacion organizacion = new Organizacion(SEMILLA_MAESTRA);
        for (Planta compania : organizacion.companias()) {
            compania.ingresar(10_000_000);
            for (Maquina maquina : compania.inventario()) {
                maquina.cambiarCarga(80);
            }
        }
        return organizacion;
    }

    /** Una organización en modo manual: no aparecen fallos solos ni se asigna nada solo. */
    private static Organizacion organizacionEnManual() {
        Organizacion organizacion = new Organizacion(SEMILLA_MAESTRA);
        organizacion.cambiarModo(ModoSimulacion.MANUAL);
        // Estas pruebas pagan overhauls y reemplazos sin vender nada: caja de sobra para no quebrar.
        for (Planta compania : organizacion.companias()) {
            compania.ingresar(10_000_000);
        }
        return organizacion;
    }

    /**
     * Lleva una máquina hasta el umbral de overhaul con fallos críticos inyectados y reparados a
     * mano, sin depender del azar. Al terminar, la máquina queda operando y libre.
     */
    private static Maquina llevarAlUmbral(Organizacion organizacion, Planta compania, int indice) {
        Maquina maquina = compania.maquina(indice);
        while (maquina.puntajeFallos() < ConfiguracionPlanta.UMBRAL_OVERHAUL) {
            compania.inyectarFallo(indice, 0, Magnitud.SEVERA);
            organizacion.tick();
            compania.clasificarSiguiente();
            compania.asignarSiguiente(maquina.sensor(0).tipoFallo());
            while (maquina.estado() != EstadoMaquina.OPERANDO) {
                organizacion.tick();
            }
        }
        return maquina;
    }

    /** Todas las máquinas ordenadas con el mismo criterio del ranking. */
    private static List<Maquina> ordenarTodas(Organizacion organizacion) {
        List<Maquina> todas = new ArrayList<>();
        for (Planta compania : organizacion.companias()) {
            todas.addAll(compania.inventario());
        }
        todas.sort(Comparator.comparingInt(Maquina::puntajeFallos).reversed()
                .thenComparingInt(Maquina::idCompania)
                .thenComparingInt(Maquina::indice));
        return todas;
    }

    @Test
    @DisplayName("la partida termina en su duración y después el tick no avanza")
    void partidaTermina() {
        Organizacion organizacion = new Organizacion(SEMILLA_MAESTRA);
        for (int i = 0; i < ConfiguracionPlanta.DURACION_PARTIDA; i++) {
            assertFalse(organizacion.partidaTerminada());
            organizacion.tick();
        }

        assertTrue(organizacion.partidaTerminada());
        organizacion.tick();
        assertEquals(ConfiguracionPlanta.DURACION_PARTIDA, organizacion.tickActual());

        organizacion.reiniciar();
        assertFalse(organizacion.partidaTerminada());
    }

    @Test
    @DisplayName("el modo llega a todas las compañías, incluida una creada después del cambio")
    void modoEnTodasLasCompanias() {
        Organizacion organizacion = new Organizacion(SEMILLA_MAESTRA);

        organizacion.cambiarModo(ModoSimulacion.MANUAL);
        Planta nueva = organizacion.crearCompania("Planta Oriente");

        assertTrue(organizacion.companias().stream().allMatch(c -> c.modo() == ModoSimulacion.MANUAL));
        assertEquals(ModoSimulacion.MANUAL, nueva.modo());
    }

    @Test
    @DisplayName("la consulta por puntaje mínimo coincide con filtrar el ranking completo")
    void rankingConPuntajeMinimo() {
        Organizacion organizacion = organizacionCargada();
        for (int i = 0; i < TICKS; i++) {
            organizacion.tick();
        }
        List<Maquina> completo = organizacion.rankingGlobal();
        int minimo = completo.get(completo.size() / 3).puntajeFallos();
        assertTrue(minimo > 0, "el mínimo debe dejar fuera a alguna máquina");

        List<Maquina> esperado = completo.stream().filter(m -> m.puntajeFallos() >= minimo).toList();
        assertEquals(esperado, organizacion.rankingGlobalConPuntajeMinimo(minimo));

        Planta compania = organizacion.compania(1);
        List<Maquina> esperadoCompania = compania.rankingFallos().stream()
                .filter(m -> m.puntajeFallos() >= minimo).toList();
        assertEquals(esperadoCompania, compania.rankingConPuntajeMinimo(minimo));
    }

    @Test
    @DisplayName("el ranking global coincide con ordenar todas las máquinas, y se rehace al reiniciar")
    void rankingGlobalCoincideConOrdenarTodo() {
        Organizacion organizacion = organizacionCargada();
        for (int i = 0; i < TICKS; i++) {
            organizacion.tick();
        }

        List<Maquina> todas = new ArrayList<>();
        for (Planta compania : organizacion.companias()) {
            todas.addAll(compania.inventario());
        }
        todas.sort(Comparator.comparingInt(Maquina::puntajeFallos).reversed()
                .thenComparingInt(Maquina::idCompania)
                .thenComparingInt(Maquina::indice));
        assertTrue(todas.get(0).puntajeFallos() > 0,
                "la simulación debe haber sumado fallos; si no, la prueba no compara nada");
        assertEquals(todas, organizacion.rankingGlobal());

        organizacion.reiniciar();
        assertEquals(todas.size(), organizacion.rankingGlobal().size());
        assertTrue(organizacion.rankingGlobal().stream().allMatch(m -> m.puntajeFallos() == 0));
    }

    @Test
    @DisplayName("una compañía creada a mitad de la simulación toma el siguiente id y el tick actual")
    void crearCompania() {
        Organizacion organizacion = new Organizacion(SEMILLA_MAESTRA);
        for (int i = 0; i < 50; i++) {
            organizacion.tick();
        }

        Planta oriente = organizacion.crearCompania("Planta Oriente");

        assertEquals(3, oriente.idCompania());
        assertEquals(Organizacion.semillaCompania(SEMILLA_MAESTRA, 3), oriente.semilla());
        assertEquals(50, oriente.tickActual());
        assertEquals(24, organizacion.rankingGlobal().size());
        assertThrows(IllegalArgumentException.class, () -> organizacion.crearCompania("  planta norte "));
        assertEquals(4, organizacion.companias().size());
    }

    @Test
    @DisplayName("la misma secuencia de ticks y creaciones repite la misma simulación")
    void creacionesReproducibles() {
        Organizacion primera = simularConCreacion();
        Organizacion segunda = simularConCreacion();

        for (int id = 0; id < primera.companias().size(); id++) {
            assertEquals(primera.compania(id).bitacora(), segunda.compania(id).bitacora());
        }
    }

    /** 50 ticks, crear "Planta Oriente" y 100 ticks más. */
    private static Organizacion simularConCreacion() {
        Organizacion organizacion = new Organizacion(SEMILLA_MAESTRA);
        for (int i = 0; i < 50; i++) {
            organizacion.tick();
        }
        organizacion.crearCompania("Planta Oriente");
        for (int i = 0; i < 100; i++) {
            organizacion.tick();
        }
        return organizacion;
    }
}
