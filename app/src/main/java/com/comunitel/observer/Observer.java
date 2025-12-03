package com.comunitel.observer;

/**
 * Interfaz para el patrón Observer.
 * Define el método para recibir notificaciones de TendencyMonitor.
 */
public interface Observer {
    /**
     * Recibe una notificación cuando una palabra alcanza el umbral de tendencia.
     * @param word La palabra que alcanzó el umbral.
     * @param count La frecuencia actual de la palabra.
     */
    void update(String word, int count);
}