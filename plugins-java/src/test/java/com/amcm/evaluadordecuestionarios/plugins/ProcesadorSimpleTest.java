package com.amcm.evaluadordecuestionarios.plugins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.amcm.evaluadordecuestionarios.BancoPreguntas;
import com.amcm.evaluadordecuestionarios.Contexto;
import com.amcm.evaluadordecuestionarios.Pregunta;
import com.amcm.evaluadordecuestionarios.Resultado;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ProcesadorSimpleTest {

    private final ProcesadorSimple plugin = new ProcesadorSimple();
    private final Pregunta pFinal = Pregunta.corta(1, "constante?", "final");

    @Test
    void id() {
        assertEquals("simple", plugin.id());
    }

    @Test
    void soportaCualquierContexto() {
        assertTrue(plugin.soporta(new Contexto(0, 0)));
        assertTrue(plugin.soporta(new Contexto(1, 1)));
        assertTrue(plugin.soporta(new Contexto(100, 30)));
    }

    @ParameterizedTest(name = "\"{0}\" es correcta")
    @ValueSource(strings = {"final", "FINAL", "  Final  ", "final.", "¡final!", "fínal"})
    void aceptaVariantesDeEscritura(String entrada) {
        Resultado r = plugin.procesar(entrada, pFinal);
        assertEquals(1.0, r.getNota(), 1e-9);
        assertEquals("correcta", r.getResumen());
    }

    @Test
    void aceptaCualquieraDeVariasRespuestas() {
        Pregunta p = Pregunta.corta(2, "?", "int", "integer");
        assertEquals(1.0, plugin.procesar("Integer", p).getNota(), 1e-9);
        assertEquals(1.0, plugin.procesar("int", p).getNota(), 1e-9);
    }

    @Test
    void incorrectaIndicaLoEsperado() {
        Pregunta p = Pregunta.corta(2, "?", "int", "integer");
        Resultado r = plugin.procesar("long", p);
        assertEquals(0.0, r.getNota(), 1e-9);
        assertTrue(r.getResumen().startsWith("incorrecta"), r.getResumen());
        assertTrue(r.getResumen().contains("int / integer"), r.getResumen());
    }

    @Test
    void entradaVaciaEsIncorrecta() {
        assertEquals(0.0, plugin.procesar("", pFinal).getNota(), 1e-9);
    }

    @Test
    void noAceptaCoincidenciaParcial() {
        assertEquals(0.0, plugin.procesar("finalizar", pFinal).getNota(), 1e-9);
        assertEquals(0.0, plugin.procesar("es final", pFinal).getNota(), 1e-9);
    }

    @Test
    void preguntaDeAlternativasNoSeEvalua() {
        Pregunta p = BancoPreguntas.todas().get(6); // P7
        Resultado r = plugin.procesar("ab", p);
        assertEquals(0.0, r.getNota(), 1e-9);
        assertTrue(r.getResumen().contains("ALTERNATIVAS"), r.getResumen());
    }

    @Test
    void preguntaLargaNoSeEvalua() {
        Pregunta p = BancoPreguntas.todas().get(8); // P9
        Resultado r = plugin.procesar("plantilla", p);
        assertEquals(0.0, r.getNota(), 1e-9);
        assertTrue(r.getResumen().contains("LARGA"), r.getResumen());
    }

    @Test
    void todasLasPreguntasCortasDelBancoAcierta() {
        String[] correctas = {"final", "int", "new", "main", "extends", "boolean"};
        for (int i = 0; i < correctas.length; i++) {
            Pregunta p = BancoPreguntas.todas().get(i);
            assertEquals(1.0, plugin.procesar(correctas[i], p).getNota(), 1e-9, "P" + p.getId());
        }
    }
}
