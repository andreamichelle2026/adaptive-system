/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.amcm.evaluadordecuestionarios;

/** Observa la respuesta del estudiante, mide sus metricas y construye el Contexto. */
public final class Monitor {

    private Monitor() {}

    public static Contexto crearContexto(String entrada) {
        int letras = TextoUtil.contarLetras(entrada);
        int palabras = TextoUtil.contarPalabras(entrada);
        return new Contexto(letras, palabras);
    }
    
}
