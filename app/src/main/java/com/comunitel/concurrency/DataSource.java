package com.comunitel.concurrency;

/**
 * Contiene constantes de configuración para las fuentes de datos y umbrales.
 */
public class DataSource {
    // Umbral que dispara la alerta de tendencia (Requisito 4)
    public static final int TENDENCY_THRESHOLD = 100; 

    // Archivos de fuentes de texto que simulan flujos de datos (Requisito 1)
    // NOTA: Asegúrate de que estos archivos existan en tu directorio de ejecución.
    public static final String[] FILE_SOURCES = {
        "fuentel.txt",
        "fuente2.txt",
        "fuente3.txt"
    };

    // Archivo de palabras prohibidas
    public static final String FORBIDDEN_WORDS_FILE = "forbidden_words.txt"; 
}