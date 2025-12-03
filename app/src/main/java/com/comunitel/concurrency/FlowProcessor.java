package com.comunitel.concurrency;

import com.comunitel.core.FrequencyManager;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

/**
 * Tarea (Runnable) para procesar un archivo de texto en un hilo separado
 * utilizando Java Streams y el patrón de programación funcional.
 */
public class FlowProcessor implements Runnable {
    private final String sourcePath;
    
    // Obtiene la única instancia del gestor de frecuencias (Singleton)
    private final FrequencyManager manager = FrequencyManager.getInstance();

    public FlowProcessor(String sourcePath) {
        this.sourcePath = sourcePath;
    }

    @Override
    public void run() {
        System.out.println("Procesando inicio: " + this.sourcePath);
        try {
            // Utilizamos Files.lines para leer el archivo de forma eficiente.
            Files.lines(Paths.get(this.sourcePath))
                 .flatMap(line -> Arrays.stream(line.split("\\s+"))) // 1. Dividir líneas en palabras por espacios
                 // 2. Limpiar puntuación, manteniendo letras, acentos y ñ (la configuración UTF-8 lo permite)
                 // [^...] significa "cualquier cosa que NO sea lo listado"
                 .map(word -> word.replaceAll("[^a-zA-ZáéíóúÁÉÍÓÚñÑ]", "")) 
                 .filter(word -> !word.isEmpty()) // 3. Eliminar cadenas vacías
                 .map(String::toLowerCase) // 4. Convertir a minúsculas
                 .filter(word -> !this.manager.isForbidden(word)) // 5. Filtrar palabras prohibidas
                 .forEach(this.manager::updateFrequency); // 6. Actualizar frecuencia de forma concurrente

            System.out.println("Procesando finalizado: " + this.sourcePath);
        } catch (IOException e) {
            System.err.println("Error al leer la fuente de datos " + this.sourcePath + ": " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error inesperado durante el procesamiento: " + e.getMessage());
        }
    }
}