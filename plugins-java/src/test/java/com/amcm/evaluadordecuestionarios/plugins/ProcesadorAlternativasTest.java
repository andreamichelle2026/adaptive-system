package com.amcm.evaluadordecuestionarios.plugins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.amcm.evaluadordecuestionarios.BancoPreguntas;
import com.amcm.evaluadordecuestionarios.Contexto;
import com.amcm.evaluadordecuestionarios.Pregunta;
import com.amcm.evaluadordecuestionarios.Resultado;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ProcesadorAlternativasTest {

    private final ProcesadorAlternativas plugin = new ProcesadorAlternativas();
    // correcta = C, 4 opciones (A..D)
    private final Pregunta p7 = BancoPreguntas.todas().get(6);

    @Test
    void id() {
        assertEquals("alternativas", plugin.id());
    }

    @Test
    void soportaSoloUnaLetraYUnaPalabra() {
        assertTrue(plugin.soporta(new Contexto(1, 1)));
        assertFalse(plugin.soporta(new Contexto(2, 1)));
        assertFalse(plugin.soporta(new Contexto(1, 2)));
        assertFalse(plugin.soporta(new Contexto(0, 0)));
    }

    @ParameterizedTest(name = "\"{0}\" -> correcta")
    @ValueSource(strings = {"C", "c", " c ", "C)", "c."})
    void respuestaCorrecta(String entrada) {
        Resultado r = plugin.procesar(entrada, p7);
        assertEquals(1.0, r.getNota(), 1e-9);
        assertTrue(r.getResumen().startsWith("correcta"), r.getResumen());
    }

    @Test
    void respuestaIncorrectaIndicaLaCorrecta() {
        Resultado r = plugin.procesar("A", p7);
        assertEquals(0.0, r.getNota(), 1e-9);
        assertTrue(r.getResumen().contains("elegiste A"), r.getResumen());
        assertTrue(r.getResumen().contains("la correcta era C"), r.getResumen());
    }

    @ParameterizedTest(name = "\"{0}\" fuera de rango")
    @ValueSource(strings = {"E", "z", "X"})
    void letraFueraDeLasOpciones(String entrada) {
        Resultado r = plugin.procesar(entrada, p7);
        assertEquals(0.0, r.getNota(), 1e-9);
        assertTrue(r.getResumen().contains("no corresponde a ninguna opcion"), r.getResumen());
    }

    @Test
    void ultimaOpcionValidaEsAceptada() {
        Resultado r = plugin.procesar("D", p7);
        assertTrue(r.getResumen().startsWith("incorrecta"), r.getResumen()); // D existe, solo es incorrecta
    }

    @Test
    void preguntaConDosOpcionesRechazaLaTercera() {
        Pregunta p = Pregunta.alternativas(99, "?", 'A', "si", "no");
        assertTrue(plugin.procesar("B", p).getResumen().startsWith("incorrecta"));
        assertTrue(plugin.procesar("C", p).getResumen().contains("no corresponde"));
    }

    @Test
    void entradaSinLetras() {
        Resultado r = plugin.procesar("1", p7);
        assertEquals(0.0, r.getNota(), 1e-9);
        assertTrue(r.getResumen().contains("no corresponde"), r.getResumen());
    }

    @Test
    void preguntaDeAlternativasP8() {
        Pregunta p8 = BancoPreguntas.todas().get(7); // correcta = B
        assertEquals(1.0, plugin.procesar("b", p8).getNota(), 1e-9);
        assertEquals(0.0, plugin.procesar("a", p8).getNota(), 1e-9);
    }

    @Test
    void preguntaQueNoEsDeAlternativas() {
        Pregunta corta = BancoPreguntas.todas().get(0);
        Resultado r = plugin.procesar("a", corta);
        assertEquals(0.0, r.getNota(), 1e-9);
        assertEquals("la pregunta no es de alternativas", r.getResumen());
    }
}
