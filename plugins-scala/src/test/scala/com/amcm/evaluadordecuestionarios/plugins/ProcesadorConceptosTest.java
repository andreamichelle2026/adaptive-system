package com.amcm.evaluadordecuestionarios.plugins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.amcm.evaluadordecuestionarios.BancoPreguntas;
import com.amcm.evaluadordecuestionarios.Concepto;
import com.amcm.evaluadordecuestionarios.Contexto;
import com.amcm.evaluadordecuestionarios.Pregunta;
import com.amcm.evaluadordecuestionarios.Resultado;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/** Prueba el plugin Scala desde Java: el contrato es el mismo. */
class ProcesadorConceptosTest {

    private static final double D = 1e-9;

    private final ProcesadorConceptos plugin = new ProcesadorConceptos();
    private final Pregunta p9 = BancoPreguntas.todas().get(8);   // 4 conceptos, peso 1.0 c/u
    private final Pregunta p10 = BancoPreguntas.todas().get(9);  // pesos 1.0 + 1.0 + 0.5

    @Test
    void id() {
        assertEquals("conceptos", plugin.id());
    }

    @Test
    void soportaMasDeCincoLetrasYVariasPalabras() {
        assertTrue(plugin.soporta(new Contexto(6, 2)));
        assertTrue(plugin.soporta(new Contexto(100, 20)));
        assertFalse(plugin.soporta(new Contexto(5, 2)));   // limite
        assertFalse(plugin.soporta(new Contexto(6, 1)));   // una sola palabra
        assertFalse(plugin.soporta(new Contexto(0, 0)));
    }

    @Test
    void respuestaCompletaP9() {
        Resultado r = plugin.procesar(
                "Una clase es una plantilla y un objeto es una instancia con atributos y metodos", p9);
        assertEquals(1.0, r.getNota(), D);
        assertTrue(r.getResumen().startsWith("cubiertos 4/4"), r.getResumen());
        assertFalse(r.getResumen().contains("faltan"), r.getResumen());
    }

    @Test
    void respuestaParcialP9() {
        Resultado r = plugin.procesar("Una clase es una plantilla", p9);
        assertEquals(0.25, r.getNota(), D);
        assertTrue(r.getResumen().startsWith("cubiertos 1/4"), r.getResumen());
        assertTrue(r.getResumen().contains("clase como plantilla"), r.getResumen());
        assertTrue(r.getResumen().contains("faltan: objeto como instancia"), r.getResumen());
    }

    @Test
    void respuestaSinConceptos() {
        Resultado r = plugin.procesar("No tengo idea de eso", p9);
        assertEquals(0.0, r.getNota(), D);
        assertTrue(r.getResumen().startsWith("cubiertos 0/4: ninguno"), r.getResumen());
    }

    @Test
    void ignoraMayusculasTildesYSignos() {
        Resultado r = plugin.procesar("¡UNA CLASE ES UN MOLDE, Y EL OBJETO UNA INSTÁNCIA!", p9);
        assertEquals(0.5, r.getNota(), D); // plantilla (molde) + instancia
    }

    @Test
    void cualquierSinonimoCubreElConcepto() {
        assertEquals(0.25, plugin.procesar("es un blueprint de algo", p9).getNota(), D);
        assertEquals(0.25, plugin.procesar("es un molde de algo", p9).getNota(), D);
    }

    @Test
    void notaPonderadaP10() {
        // total = 2.5
        assertEquals(1.0 / 2.5, plugin.procesar("el for usa un contador", p10).getNota(), D);
        assertEquals(1.0 / 2.5, plugin.procesar("el while depende de una condicion", p10).getNota(), D);
        assertEquals(0.5 / 2.5, plugin.procesar("ambos repiten codigo", p10).getNota(), D);
    }

    @Test
    void respuestaCompletaP10() {
        Resultado r = plugin.procesar(
                "El for se usa cuando conozco el numero de iteraciones y el while depende de una condicion, ambos repiten codigo", p10);
        assertEquals(1.0, r.getNota(), D);
    }

    @Test
    void rubricaSinConceptosDevuelveCero() {
        Pregunta vacia = Pregunta.larga(99, "pregunta sin rubrica");
        Resultado r = plugin.procesar("cualquier respuesta larga", vacia);
        assertEquals(0.0, r.getNota(), D);
        assertTrue(r.getResumen().startsWith("cubiertos 0/0"), r.getResumen());
    }

    @Test
    void conceptoConPesoDistintoSePondera() {
        Pregunta p = Pregunta.larga(98, "?",
                new Concepto("a", 3.0, "alfa"),
                new Concepto("b", 1.0, "beta"));
        assertEquals(0.75, plugin.procesar("solo alfa aqui", p).getNota(), D);
        assertEquals(0.25, plugin.procesar("solo beta aqui", p).getNota(), D);
    }

    @Test
    void preguntaCortaNoSeEvalua() {
        Pregunta corta = BancoPreguntas.todas().get(0);
        Resultado r = plugin.procesar("una respuesta cualquiera", corta);
        assertEquals(0.0, r.getNota(), D);
        assertTrue(r.getResumen().contains("no es de respuesta abierta"), r.getResumen());
    }

    @Test
    void notaSiempreEntreCeroYUno() {
        for (String s : new String[]{"", "x", "clase plantilla instancia atributo metodo for while repiten"}) {
            double n = plugin.procesar(s, p9).getNota();
            assertTrue(n >= 0.0 && n <= 1.0, "nota fuera de rango: " + n);
        }
    }

    /**
     * Limitacion conocida: se busca con texto.contains(sinonimo), por lo que
     * "for" coincide dentro de "forma" y se da por cubierto un concepto que el
     * estudiante no menciono. Quita @Disabled cuando se compare por palabra completa.
     */
    @Test
    @Disabled("Falso positivo conocido: coincidencia por subcadena ('for' dentro de 'forma')")
    void noDebeCubrirConceptoPorSubcadena() {
        Resultado r = plugin.procesar("es una forma de hacer las cosas", p10);
        assertEquals(0.0, r.getNota(), D);
    }
}
