package com.comunitel.observer;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Observador que registra las alertas de tendencia en un archivo de registro.
 */
public class FileObserver implements Observer {
    private static final String LOG_FILE = "alertas.log";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void update(String word, int count) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String logEntry = String.format("[%s] ¡ALERTA DE TENDENCIA! La palabra '%s' ha superado las %d apariciones.\n", 
                                        timestamp, word, count);

        try (FileWriter fw = new FileWriter(LOG_FILE, true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.print(logEntry);
        } catch (IOException e) {
            System.err.println("Error al escribir en el archivo de alertas: " + e.getMessage());
        }
    }
}