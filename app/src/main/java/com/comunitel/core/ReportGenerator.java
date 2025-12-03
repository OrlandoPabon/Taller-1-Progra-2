package com.comunitel.core;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Clase de utilidad para generar reportes del estado de las frecuencias.
 */
public class ReportGenerator {
    private static final String REPORT_FILE = "reporte_final.txt";

    /**
     * Genera un reporte completo de todas las palabras y sus frecuencias,
     * ordenado alfabéticamente (Requisito 5).
     * @param frequencies El mapa completo de frecuencias.
     */
    public static void generateFullReport(Map<String, Integer> frequencies) {
        // Ordenar alfabéticamente por palabra
        List<Map.Entry<String, Integer>> sortedList = frequencies.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .collect(Collectors.toList());

        try (FileWriter fw = new FileWriter(REPORT_FILE);
             PrintWriter pw = new PrintWriter(fw)) {

            for (Map.Entry<String, Integer> entry : sortedList) {
                pw.printf("%s: %d\n", entry.getKey(), entry.getValue());
            }
            System.out.println("Reporte completo generado en: " + REPORT_FILE);
        } catch (IOException e) {
            System.err.println("Error al generar el reporte: " + e.getMessage());
        }
    }

    /**
     * Obtiene una lista de las 10 palabras más frecuentes, ordenadas descendentemente.
     * @param frequencies El mapa completo de frecuencias.
     * @return Una lista del Top 10.
     */
    public static List<Map.Entry<String, Integer>> getTop10Words(Map<String, Integer> frequencies) {
        return frequencies.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())) // Ordenar por frecuencia descendente
                .limit(10)
                .collect(Collectors.toList());
    }
}