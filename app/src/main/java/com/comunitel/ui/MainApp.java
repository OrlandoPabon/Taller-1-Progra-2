package com.comunitel.ui;

import com.comunitel.concurrency.FlowProcessor;
import com.comunitel.core.FrequencyManager;
import javax.swing.SwingUtilities;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.io.File; // Necesario para la depuración

/**
 * Clase principal que inicializa el sistema, carga las fuentes de datos 
 * de forma concurrente y lanza la interfaz gráfica Swing.
 */
public class MainApp {
    
    // Rutas a los archivos de entrada (Requisito 1)
    private static final String[] SOURCE_FILES = {
        "fuente1.txt", // CORREGIDO: Usando el número '1' en lugar de la letra 'l'
        "fuente2.txt", 
        "fuente3.txt"
    };

    // Obtener la instancia Singleton
    private static final FrequencyManager manager = FrequencyManager.getInstance();

    public static void main(String[] args) {
        
        System.out.println("Iniciando Inversiones Comunitel: Monitor de Tendencias...");
        
        // --- INICIO: DEBUGGING DE RUTAS DE ARCHIVOS ---
        // Esto nos mostrará el directorio exacto donde el programa está buscando los archivos.
        String cwd = System.getProperty("user.dir");
        System.out.println("DEBUG: Directorio de Trabajo Actual (CWD): " + cwd);
        
        // Mostrar la ruta absoluta que espera encontrar para el primer archivo
        File expectedFile = new File(SOURCE_FILES[0]);
        System.out.println("DEBUG: Ruta Absoluta esperada para 'fuente1.txt': " + expectedFile.getAbsolutePath());
        System.out.println("DEBUG: Verifique que 'fuente1.txt', 'fuente2.txt', 'fuente3.txt' y 'forbidden_words.txt' estén en el CWD.");
        // --- FIN: DEBUGGING DE RUTAS DE ARCHIVOS ---
        
        // Ejecutar el procesamiento de archivos en el pool de hilos (Requisito 1)
        processSourcesConcurrently();

        // Lanzar la interfaz de usuario en el hilo de despacho de eventos de Swing
        SwingUtilities.invokeLater(() -> {
            new MonitorUI(manager).setVisible(true);
        });
    }
    
    /**
     * Inicia el procesamiento concurrente de todas las fuentes de datos.
     */
    private static void processSourcesConcurrently() {
        // Crear un pool de hilos (ExecutorService) con un tamaño fijo para controlar la concurrencia
        // Usamos un tamaño de pool igual al número de archivos o al número de núcleos de CPU si es mayor.
        int poolSize = Math.min(SOURCE_FILES.length, Runtime.getRuntime().availableProcessors());
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        
        System.out.println("Iniciando procesamiento concurrente con un pool de " + poolSize + " hilos.");

        // Asignar cada archivo a una tarea FlowProcessor y enviarla al ExecutorService
        for (String filePath : SOURCE_FILES) {
            executor.submit(new FlowProcessor(filePath));
        }

        // Cerrar el ExecutorService después de que se completen todas las tareas.
        executor.shutdown(); 
        
        // Opcional: Esperar un tiempo prudente para que todas las tareas terminen
        try {
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                System.out.println("Advertencia: No todas las tareas terminaron en 60 segundos.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Procesamiento de archivos interrumpido.");
        }
        
        System.out.println("Procesamiento inicial de archivos completado.");
    }
}