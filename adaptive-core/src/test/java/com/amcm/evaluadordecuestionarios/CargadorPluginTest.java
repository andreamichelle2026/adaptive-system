package com.amcm.evaluadordecuestionarios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * adaptive-core no depende de los plugins reales, asi que se prueba la
 * reflexion con plugins de prueba definidos aqui mismo.
 */
class CargadorPluginTest {

    public static class PluginValido implements ProcesadorPlugin {
        public String id() { return "valido"; }
        public boolean soporta(Contexto contexto) { return true; }
        public Resultado procesar(String entrada, Pregunta pregunta) { return new Resultado("ok", 1.0); }
    }

    /** Cumple el contrato pero no tiene constructor sin argumentos. */
    public static class PluginSinConstructorVacio implements ProcesadorPlugin {
        public PluginSinConstructorVacio(int x) {}
        public String id() { return "sin-ctor"; }
        public boolean soporta(Contexto contexto) { return true; }
        public Resultado procesar(String entrada, Pregunta pregunta) { return new Resultado("", 0.0); }
    }

    /** Constructor que falla: la reflexion lo envuelve en InvocationTargetException. */
    public static class PluginQueFallaAlCrearse implements ProcesadorPlugin {
        public PluginQueFallaAlCrearse() { throw new IllegalStateException("boom"); }
        public String id() { return "falla"; }
        public boolean soporta(Contexto contexto) { return true; }
        public Resultado procesar(String entrada, Pregunta pregunta) { return new Resultado("", 0.0); }
    }

    @Test
    void creaPluginValidoPorNombre() throws Exception {
        ProcesadorPlugin p = CargadorPlugin.crear(PluginValido.class.getName());
        assertInstanceOf(PluginValido.class, p);
        assertEquals("valido", p.id());
    }

    @Test
    void cadaLlamadaDevuelveUnaInstanciaNueva() throws Exception {
        ProcesadorPlugin a = CargadorPlugin.crear(PluginValido.class.getName());
        ProcesadorPlugin b = CargadorPlugin.crear(PluginValido.class.getName());
        assertNotSame(a, b);
    }

    @Test
    void claseInexistente() {
        assertThrows(ClassNotFoundException.class,
                () -> CargadorPlugin.crear("com.amcm.NoExiste"));
    }

    @Test
    void claseQueNoCumpleElContrato() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CargadorPlugin.crear("java.lang.String"));
        assertTrue(e.getMessage().contains("ProcesadorPlugin"));
    }

    @Test
    void sinConstructorSinArgumentos() {
        assertThrows(NoSuchMethodException.class,
                () -> CargadorPlugin.crear(PluginSinConstructorVacio.class.getName()));
    }

    @Test
    void constructorQueLanzaExcepcion() {
        assertThrows(java.lang.reflect.InvocationTargetException.class,
                () -> CargadorPlugin.crear(PluginQueFallaAlCrearse.class.getName()));
    }

    @Test
    void nombreNulo() {
        assertThrows(NullPointerException.class, () -> CargadorPlugin.crear(null));
    }
}
