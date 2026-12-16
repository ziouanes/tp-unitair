package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import pack1.Counter;

/** Exercice 4 – question 7 : @RepeatedTest (code identique au sujet) */
public class CounterRepeatedTest {
    private Counter counter;

    @BeforeEach
    public void setUp() {
        counter = new Counter();
        System.out.println("Initialisation du compteur...");
    }

    @AfterEach
    public void tearDown() {
        counter = null;
        System.out.println("Nettoyage du compteur...");
    }

    @Test
    @RepeatedTest(2)
    public void testIncrement() {
        counter.increment();
        System.out.println("Test Incrémenter");
        assertEquals(1, counter.getCount());
    }

    @Test
    public void testDecrement() {
        counter.decrement();
        System.out.println("Test Décrémenter");
        assertEquals(-1, counter.getCount());
    }
}
