/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.amcm.evaluadordecuestionarios;

import java.util.List;

/** 12 preguntas de fundamentos de Java: 6 cortas + 2 de alternativas + 2 abiertas. */
public final class BancoPreguntas {

    private BancoPreguntas() {}

    public static List<Pregunta> todas() {
        return List.of(
            // ---------- Respuesta corta (modo validacion -> ProcesadorSimple, Java) ----------
            Pregunta.corta(1, "Que palabra clave se usa para declarar una constante (variable que no cambia)?", "final"),
            Pregunta.corta(2, "Cual es el tipo primitivo para numeros enteros de 32 bits?", "int"),
            Pregunta.corta(3, "Que palabra clave se usa para crear un objeto nuevo?", "new"),
            Pregunta.corta(4, "Como se llama el metodo donde empieza a ejecutarse un programa Java?", "main"),
            Pregunta.corta(5, "Que palabra clave se usa para que una clase herede de otra?", "extends"),
            Pregunta.corta(6, "Que tipo primitivo almacena solo verdadero o falso?", "boolean"),

            // ---------- Alternativas (A-D -> ProcesadorAlternativas, Java) ----------
            Pregunta.alternativas(7, "Cual de los siguientes NO es un tipo primitivo en Java?", 'C',
                "int", "boolean", "String", "double"),
            Pregunta.alternativas(8, "Que imprime System.out.println(7 / 2); ?", 'B',
                "3.5", "3", "4", "3.0"),

            // ---------- Respuesta abierta (sin modo validacion -> ProcesadorConceptos, Scala) ----------
            Pregunta.larga(9, "Explica que es una clase y que es un objeto en Java.",
                new Concepto("clase como plantilla", 1.0, "plantilla", "molde", "modelo", "plano", "blueprint"),
                new Concepto("objeto como instancia", 1.0, "instancia", "instanci", "ejemplar"),
                new Concepto("atributos / estado", 1.0, "atributo", "propiedad", "campo", "estado", "variables"),
                new Concepto("metodos / comportamiento", 1.0, "metodo", "comportamiento", "acciones", "funciones")),
            Pregunta.larga(10, "Explica la diferencia entre un bucle for y un bucle while.",
                new Concepto("for: iteraciones conocidas", 1.0, "for", "contador",
                        "numero de iteraciones", "numero de repeticiones", "cantidad de repeticiones", "veces conocidas"),
                new Concepto("while: depende de una condicion", 1.0, "while", "condicion", "mientras", "se cumpla"),
                new Concepto("ambos repiten codigo", 0.5, "repit", "repeti", "iterac", "itera", "ciclo"))
        );
    }
}
