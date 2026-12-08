package com.amcm.evaluadordecuestionarios;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MonitorTest {

    private static void verificar(String entrada, int letras, int palabras) {
        Contexto c = Monitor.crearContexto(entrada);
        assertEquals(letras, c.getCantidadLetras(), "letras de '" + entrada + "'");
        assertEquals(palabras, c.getCantidadPalabras(), "palabras de '" + entrada + "'");
    }

    @Test void unaPalabra()            { verificar("final", 5, 1); }
    @Test void unaLetra()              { verificar("c", 1, 1); }
    @Test void variasPalabras()        { verificar("Es una plantilla", 14, 3); }
    @Test void espaciosMultiples()     { verificar("  hola   mundo  ", 9, 2); }
    @Test void tildesCuentanComoLetra(){ verificar("\u00C9l", 2, 1); }
    @Test void guionSeparaPalabras()   { verificar("a-b", 2, 2); }
    @Test void soloDigitos()           { verificar("123", 0, 1); }
    @Test void soloSignos()            { verificar("\u00A1\u00A1\u00A1???", 0, 0); }
    @Test void vacia()                 { verificar("", 0, 0); }
    @Test void soloEspacios()          { verificar("    ", 0, 0); }
    @Test void nula()                  { verificar(null, 0, 0); }
    @Test void letraConParentesis()    { verificar("B)", 1, 1); }
}
