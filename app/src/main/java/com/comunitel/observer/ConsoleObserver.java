package com.comunitel.observer;

/**
 * Observador que imprime las alertas de tendencia en la consola.
 */
public class ConsoleObserver implements Observer {

    @Override
    public void update(String word, int count) {
        System.out.printf("¡ALERTA DE TENDENCIA! La palabra '%s' ha superado las %d apariciones.\n", word, count);
    }
}