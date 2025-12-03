package com.comunitel.core;

import com.comunitel.concurrency.DataSource;
import com.comunitel.observer.TendencyMonitor;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Gestor centralizado de frecuencias de palabras. Implementa el patrón Singleton
 * y maneja la persistencia (serialización con Gson) y el patrón Observer.
 */
public class FrequencyManager {
    // 🛑 IMPORTANTE: Ruta absoluta para guardar el estado (Requisito 3)
    private static final String STATE_FILE = "C:\\Users\\Ryzen\\Desktop\\proyect\\frequency_state.json"; 
    
    private final ConcurrentHashMap<String, Integer> frequencies = this.loadState();
    private Set<String> forbiddenWords = new HashSet<>();
    private final TendencyMonitor monitor = new TendencyMonitor();
    
    private static FrequencyManager instance;

    private FrequencyManager() {
        this.loadForbiddenWords();
    }

    public static FrequencyManager getInstance() {
        if (instance == null) {
            instance = new FrequencyManager();
        }
        return instance;
    }

    /**
     * Actualiza la frecuencia de una palabra y verifica si alcanzó el umbral de tendencia.
     * @param word La palabra a actualizar (ya en minúsculas y limpia).
     */
    public void updateFrequency(String word) {
        // compute garantiza que la actualización sea atómica (hilos seguros)
        this.frequencies.compute(word, (k, v) -> {
            int newCount = v == null ? 1 : v + 1;
            
            // Verificar tendencia (Requisito 4)
            if (newCount == DataSource.TENDENCY_THRESHOLD) { 
                this.monitor.notifyObservers(word, newCount);
            }
            return newCount;
        });
    }

    /**
     * Devuelve la frecuencia de una palabra, o 0 si no existe. (Requerido por la GUI)
     */
    public int getWordFrequency(String word) {
        // Aseguramos la minúscula para la búsqueda
        return this.frequencies.getOrDefault(word.toLowerCase(), 0); 
    }

    /**
     * Carga el estado serializado del disco.
     */
    private ConcurrentHashMap<String, Integer> loadState() {
        try (FileReader reader = new FileReader(STATE_FILE)) {
            Gson gson = new Gson();
            Type type = new TypeToken<ConcurrentHashMap<String, Integer>>() {}.getType();
            ConcurrentHashMap<String, Integer> loadedState = gson.fromJson(reader, type);
            if (loadedState != null) {
                System.out.println("Estado del sistema cargado exitosamente.");
                return loadedState;
            }
        } catch (IOException e) {
            System.out.println("No se encontró estado guardado, iniciando vacío.");
        }
        return new ConcurrentHashMap<>();
    }

    /**
     * Serializa el estado actual del mapa de frecuencias al disco (Requisito 3 y 5).
     */
    public void serializeState() {
        try (FileWriter writer = new FileWriter(STATE_FILE)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(this.frequencies, writer);
            System.out.println("Estado del sistema serializado en: " + STATE_FILE);
        } catch (IOException e) {
            System.err.println("Error al serializar el estado: " + e.getMessage());
        }
    }

    /**
     * Carga las palabras prohibidas desde el archivo.
     */
    private void loadForbiddenWords() {
        try {
            this.forbiddenWords = Files.lines(Paths.get(DataSource.FORBIDDEN_WORDS_FILE))
                                        .map(String::toLowerCase)
                                        .collect(Collectors.toSet());
            System.out.println("Lista de palabras prohibidas cargada.");
        } catch (IOException e) {
            System.err.println("Advertencia: No se pudo cargar el archivo de palabras prohibidas: " + e.getMessage());
            this.forbiddenWords = Collections.emptySet(); // Usar conjunto vacío como fallback
        }
    }

    /**
     * Verifica si una palabra está en la lista de prohibidas.
     */
    public boolean isForbidden(String word) {
        return this.forbiddenWords.contains(word);
    }

    public Map<String, Integer> getFrequencies() {
        return this.frequencies;
    }
    
    public TendencyMonitor getMonitor() {
        return this.monitor;
    }
}