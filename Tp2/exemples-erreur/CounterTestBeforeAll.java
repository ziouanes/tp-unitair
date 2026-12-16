package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import pack1.Counter;

/**
 * Exercice 4 – questions 5 et 6.
 * Ce fichier est volontairement HORS de src/ : il ne compile pas dans le build normal
 * car il provoque une erreur JUnit. Voir README.md pour le lancer.
 */
public class CounterTestBeforeAll {
    private Counter counter;

    @BeforeAll                       // ERREUR : la méthode n'est pas static
    public void setUp() {
        counter = new Counter();
        System.out.println("Initialisation du compteur...");
    }

    @AfterAll                        // ERREUR : la méthode n'est pas static
    public void tearDown() {
        counter = null;
        System.out.println("Nettoyage du compteur...");
    }

    @Test
    public void testIncrement() {
        counter.increment();
        assertEquals(1, counter.getCount());
    }

    @Test
    public void testDecrement() {
        counter.decrement();
        assertEquals(-1, counter.getCount());
    }
}
