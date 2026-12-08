package com.amcm.evaluadordecuestionarios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SelectorPluginTest {

    @Test
    @DisplayName("1 letra y 1 palabra -> ProcesadorAlternativas")
    void unaLetraUnaPalabra() {
        assertEquals(SelectorPlugin.CLASE_ALTERNATIVAS,
                SelectorPlugin.seleccionar(new Contexto(1, 1)));
    }

    @ParameterizedTest(name = "{0} letras, 1 palabra -> ProcesadorSimple")
    @CsvSource({"2", "3", "7", "50"})
    void variasLetrasUnaPalabra(int letras) {
        assertEquals(SelectorPlugin.CLASE_SIMPLE,
                SelectorPlugin.seleccionar(new Contexto(letras, 1)));
    }

    @ParameterizedTest(name = "{0} letras, {1} palabras -> ProcesadorConceptos")
    @CsvSource({"6,2", "14,3", "120,20"})
    void masDeCincoLetrasYVariasPalabras(int letras, int palabras) {
        assertEquals(SelectorPlugin.CLASE_CONCEPTOS,
                SelectorPlugin.seleccionar(new Contexto(letras, palabras)));
    }

    @ParameterizedTest(name = "limite: {0} letras, {1} palabras -> ProcesadorSimple (por defecto)")
    @CsvSource({
            "5,2",   // letras no supera 5
            "3,2",   // pocas letras, varias palabras
            "2,2",
            "0,0",   // entrada vacia
            "0,1",   // solo digitos: "123"
            "1,2"    // contexto imposible con 1 letra pero cae en el defecto
    })
    void reglaPorDefecto(int letras, int palabras) {
        assertEquals(SelectorPlugin.CLASE_SIMPLE,
                SelectorPlugin.seleccionar(new Contexto(letras, palabras)));
    }

    @Test
    @DisplayName("el selector solo devuelve nombres de clase, no crea objetos")
    void devuelveNombresCompletos() {
        assertEquals("com.amcm.evaluadordecuestionarios.plugins.ProcesadorSimple",
                SelectorPlugin.CLASE_SIMPLE);
        assertEquals("com.amcm.evaluadordecuestionarios.plugins.ProcesadorAlternativas",
                SelectorPlugin.CLASE_ALTERNATIVAS);
        assertEquals("com.amcm.evaluadordecuestionarios.plugins.ProcesadorConceptos",
                SelectorPlugin.CLASE_CONCEPTOS);
    }

    // ---------- motivo() ----------

    @Test
    void motivoAlternativas() {
        String m = SelectorPlugin.motivo(new Contexto(1, 1));
        assertTrue(m.contains("una letra y una palabra"), m);
        assertTrue(m.endsWith("(1 letras, 1 palabras)"), m);
    }

    @Test
    void motivoSimple() {
        String m = SelectorPlugin.motivo(new Contexto(5, 1));
        assertTrue(m.contains("una sola palabra"), m);
        assertTrue(m.endsWith("(5 letras, 1 palabras)"), m);
    }

    @Test
    void motivoConceptos() {
        String m = SelectorPlugin.motivo(new Contexto(14, 3));
        assertTrue(m.contains("varias palabras"), m);
        assertTrue(m.contains("rubrica"), m);
        assertTrue(m.endsWith("(14 letras, 3 palabras)"), m);
    }

    @Test
    void motivoPorDefecto() {
        String m = SelectorPlugin.motivo(new Contexto(4, 2));
        assertTrue(m.contains("fuera de los escenarios"), m);
        assertTrue(m.endsWith("(4 letras, 2 palabras)"), m);
    }

    // ---------- Monitor + Selector ----------

    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource(delimiter = '|', value = {
            "c                                 | ALTERNATIVAS",
            "final                             | SIMPLE",
            "Es una plantilla                  | CONCEPTOS",
            "if x                              | SIMPLE",
            "123                               | SIMPLE"
    })
    void monitorMasSelector(String entrada, String esperado) {
        String clase = SelectorPlugin.seleccionar(Monitor.crearContexto(entrada.trim()));
        String simple = clase.substring(clase.lastIndexOf('.') + 1);
        String nombre = switch (esperado.trim()) {
            case "ALTERNATIVAS" -> "ProcesadorAlternativas";
            case "CONCEPTOS" -> "ProcesadorConceptos";
            default -> "ProcesadorSimple";
        };
        assertEquals(nombre, simple);
    }

    @Test
    void entradaVaciaVaAlPluginPorDefecto() {
        assertEquals(SelectorPlugin.CLASE_SIMPLE,
                SelectorPlugin.seleccionar(Monitor.crearContexto("")));
    }
}
