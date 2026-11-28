/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.amcm.evaluadordecuestionarios;

/*
 * Clase de datos que representa la métrica de cada respuesta:
 * cantidad de letras y cantidad de palabras.
*/

public class Contexto {
    private final int cantidadLetras;
    private final int cantidadPalabras;

    public Contexto(int cantidadLetras, int cantidadPalabras) {
        this.cantidadLetras = cantidadLetras;
        this.cantidadPalabras = cantidadPalabras;
    }

    public int getCantidadLetras() { return cantidadLetras; }
    public int getCantidadPalabras() { return cantidadPalabras; }
}
