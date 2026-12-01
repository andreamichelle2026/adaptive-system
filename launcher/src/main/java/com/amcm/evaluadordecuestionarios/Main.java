/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.amcm.evaluadordecuestionarios;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Cuestionario de fundamentos de Java. Por cada pregunta:
 *  1) Monitor mide la respuesta y construye el Contexto (letras y palabras);
 *  2) SelectorPlugin devuelve el nombre de la clase a usar y el motivo;
 *  3) CargadorPlugin la crea con reflection y valida que cumpla ProcesadorPlugin;
 *  4) se ejecuta procesar(entrada, pregunta) y se registra el resultado.
 */
public class Main {

    public static void main(String[] args) {
        List<Pregunta> preguntas = BancoPreguntas.todas();
        List<RegistroEjecucion> registros = new ArrayList<>();
        Scanner teclado = new Scanner(System.in);

        System.out.println("=== Cuestionario: fundamentos de Java (plugins Java + Scala) ===");
        System.out.println("Responde cada pregunta y pulsa Enter. Son " + preguntas.size() + " preguntas.");

        for (Pregunta pregunta : preguntas) {
        
        // Mostrar y leer. Imprime el número, el tipo y el enunciado. 
        // Si la pregunta es de alternativas, también lista las opciones rotuladas A, B, C, D. 
        // Luego lee la respuesta del estudiante.
            
            System.out.printf("%nPregunta %d/%d [%s]%n%s%n",
                    pregunta.getId(), preguntas.size(), pregunta.getTipo(), pregunta.getEnunciado());
            if (pregunta.getTipo() == TipoPregunta.ALTERNATIVAS) {
                char letra = 'A';
                for (String opcion : pregunta.getOpciones()) {
                    System.out.println("  " + letra + ") " + opcion);
                    letra++;
                }
            }
            System.out.print("> ");
            String entrada = teclado.nextLine();

        // Medir (Monitor). Cuenta las letras y las palabras de la respuesta 
        // y las guarda en el objeto contexto.
            Contexto contexto = Monitor.crearContexto(entrada);

        // Decidir (SelectorPlugin). 
        // SelectorPlugin.seleccionar(contexto) devuelve el nombre de la clase 
        // que debe evaluar la respuesta, y motivo(contexto) explica por qué:
        //      1 letra y 1 palabra → ProcesadorAlternativas (Java)
        //      Varias letras y 1 palabra → ProcesadorSimple (Java)
        //      Más de 5 letras y varias palabras → ProcesadorConceptos (Scala)
        //      Cualquier otro caso → ProcesadorSimple
            String nombreClase = SelectorPlugin.seleccionar(contexto);
            String motivo = SelectorPlugin.motivo(contexto);

            try {
        // Cargar y ejecutar. 
        // CargadorPlugin.crear(nombreClase) crea el objeto plugin mediante reflexión 
        // y comprueba que cumpla el contrato ProcesadorPlugin. 
        // Después Main verifica con soporta(contexto) que el plugin acepta esa respuesta.
                ProcesadorPlugin plugin = CargadorPlugin.crear(nombreClase);
                if (!plugin.soporta(contexto)) {
                    throw new IllegalStateException("el plugin '" + plugin.id() + "' no soporta este contexto");
                }

        // Ejecutar y registrar. Lllama a plugin.procesar(entrada, pregunta), 
        // que devuelve un Resultado con un resumen y una nota entre 0.0 y 1.0.
                Resultado resultado = plugin.procesar(entrada, pregunta);

        // Con ese resultado, se muestra al usuario el plugin usado, la clase cargada, 
        // el motivo de la selección, el resumen y la nota, y añade un RegistroEjecucion con estado OK.
                System.out.println();
                System.out.println("  Plugin usado : " + plugin.id());
                System.out.println("  Clase cargada: " + nombreClase);
                System.out.println("  Contrato     : cumple ProcesadorPlugin (validado)");
                System.out.println("  Motivo       : " + motivo);
                System.out.println("  Resultado    : " + resultado.getResumen());
                System.out.printf("  Nota         : %.2f%n", resultado.getNota());

                registros.add(new RegistroEjecucion(pregunta.getId(), pregunta.getTipo(),
                        plugin.id(), nombreClase, resultado.getNota(), "OK"));
            } catch (Exception e) {
                System.out.println();
                System.out.println("  No se pudo ejecutar el plugin " + nombreClase + ": " + e.getMessage());
                registros.add(new RegistroEjecucion(pregunta.getId(), pregunta.getTipo(),
                        "-", nombreClase, 0.0, "ERROR"));
            }

            System.out.println();
        }

        // imprimirRegistro muestra una tabla con pregunta, tipo, plugin, clase, estado y nota, y calcula la nota final: 
        // la suma de las notas, expresada sobre el total de preguntas.
        imprimirRegistro(registros);
    }


    private static void imprimirRegistro(List<RegistroEjecucion> registros) {
        final String formato = "%-4s %-12s %-12s %-22s %-7s %5s%n";
        System.out.println();
        System.out.println("=== Registro de ejecucion ===");
        System.out.printf(formato, "P", "Tipo", "Plugin", "Clase", "Estado", "Nota");
        System.out.println("-".repeat(67));

        double total = 0.0;
        for (RegistroEjecucion r : registros) {
            total += r.nota();
            String clase = r.nombreClase().substring(r.nombreClase().lastIndexOf('.') + 1);
            System.out.printf("P%-3d %-12s %-12s %-22s %-7s %5.2f%n",
                    r.idPregunta(), r.tipo(), r.idPlugin(), clase, r.estado(), r.nota());
        }
        System.out.println("-".repeat(67));
        System.out.printf("Nota final: %.1f / %d  (equivalente a %.1f / 10)%n",
                total, registros.size(), registros.isEmpty() ? 0.0 : total * 10.0 / registros.size());
    }
}
