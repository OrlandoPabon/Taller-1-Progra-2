package com.comunitel.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * El sujeto (Subject) del patrón Observer.
 * Notifica a todos los observadores cuando una palabra clave alcanza una tendencia.
 */
public class TendencyMonitor {
    private final List<Observer> observers = new ArrayList<>();

    /**
     * Adjunta un nuevo observador a la lista.
     * @param observer El observador a adjuntar.
     */
    public void attach(Observer observer) {
        this.observers.add(observer);
    }

    /**
     * Desvincula un observador de la lista (no usado en este ejemplo, pero buena práctica).
     * @param observer El observador a desvincular.
     */
    public void detach(Observer observer) {
        this.observers.remove(observer);
    }

    /**
     * Notifica a todos los observadores sobre una nueva tendencia.
     * @param word La palabra clave.
     * @param count La frecuencia.
     */
    public void notifyObservers(String word, int count) {
        for (Observer observer : this.observers) {
            observer.update(word, count);
        }
    }
}