package com.amcm.evaluadordecuestionarios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Prueba de integracion: Monitor -> Selector -> Cargador (reflexion) -> plugin real.
 * Necesita los plugins Java y Scala en el classpath (scope runtime en el pom del launcher).
 */
class IntegracionPluginsTest {

    private static Resultado ejecutar(String entrada, Pregunta pregunta) throws Exception {
        Contexto ctx = Monitor.crearContexto(entrada);
        ProcesadorPlugin plugin = CargadorPlugin.crear(SelectorPlugin.seleccionar(ctx));
        assertTrue(plugin.soporta(ctx), "el plugin '" + plugin.id() + "' no soporta " + entrada);
        return plugin.procesar(entrada, pregunta);
    }

    @ParameterizedTest
    @CsvSource({
            "com.amcm.evaluadordecuestionarios.plugins.ProcesadorSimple,       simple",
            "com.amcm.evaluadordecuestionarios.plugins.ProcesadorAlternativas, alternativas",
            "com.amcm.evaluadordecuestionarios.plugins.ProcesadorConceptos,    conceptos"
    })
    void lasTresClasesDelSelectorSePuedenCargar(String clase, String id) throws Exception {
        assertEquals(id, CargadorPlugin.crear(clase.trim()).id());
    }

    @Test
    void elPluginElegidoSiempreSoportaElContexto() throws Exception {
        for (String entrada : List.of("", "c", "final", "if x", "123", "Es una plantilla", "ab cd ef gh")) {
            Contexto ctx = Monitor.crearContexto(entrada);
            ProcesadorPlugin p = CargadorPlugin.crear(SelectorPlugin.seleccionar(ctx));
            assertTrue(p.soporta(ctx), "no soporta: '" + entrada + "' con " + p.id());
        }
    }

    @Test
    void cuestionarioConRespuestasIdealesObtieneNotaMaxima() throws Exception {
        List<String> ideales = List.of(
                "final", "int", "new", "main", "extends", "boolean",
                "C", "B",
                "Una clase es una plantilla y un objeto es una instancia con atributos y metodos",
                "El for se usa cuando conozco el numero de iteraciones y el while depende de una condicion, ambos repiten codigo");
        List<Pregunta> preguntas = BancoPreguntas.todas();
        assertEquals(preguntas.size(), ideales.size());

        double total = 0;
        for (int i = 0; i < preguntas.size(); i++) {
            double nota = ejecutar(ideales.get(i), preguntas.get(i)).getNota();
            assertEquals(1.0, nota, 1e-9, "P" + preguntas.get(i).getId());
            total += nota;
        }
        assertEquals(10.0, total, 1e-9);
    }

    @Test
    void cuestionarioConRespuestasVaciasObtieneCero() throws Exception {
        for (Pregunta p : BancoPreguntas.todas()) {
            assertEquals(0.0, ejecutar("", p).getNota(), 1e-9, "P" + p.getId());
        }
    }

    /**
     * Caracterizacion: una pregunta CORTA respondida con una frase se deriva a
     * ProcesadorConceptos, que la rechaza y da 0 aunque la respuesta contenga la palabra correcta.
     */
    @Test
    void fraseEnPreguntaCortaSeDerivaAConceptosYDaCero() throws Exception {
        Pregunta p1 = BancoPreguntas.todas().get(0);
        Resultado r = ejecutar("se usa la palabra final", p1);
        assertEquals(0.0, r.getNota(), 1e-9);
        assertTrue(r.getResumen().contains("no es de respuesta abierta"), r.getResumen());
    }

    /** Caracterizacion: una palabra en pregunta de alternativas va a Simple, que la rechaza. */
    @Test
    void palabraEnPreguntaDeAlternativasSeDerivaASimpleYDaCero() throws Exception {
        Pregunta p7 = BancoPreguntas.todas().get(6);
        Resultado r = ejecutar("String", p7);
        assertEquals(0.0, r.getNota(), 1e-9);
        assertTrue(r.getResumen().contains("ALTERNATIVAS"), r.getResumen());
    }
}
