package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pack1.Counter;

/** Exercice 4 – question 4 : @BeforeEach / @AfterEach */
public class CounterTest {
    private static Counter counter;

    @BeforeAll
    public static void setUp() {
        counter = new Counter();
        System.out.println("Initialisation du compteur...");
    }

    @AfterEach
    public void tearDown() {
        counter = null;
        System.out.println("Nettoyage du compteur...");
    }

    @Test
    public static void testIncrement() {
        counter.increment();
        assertEquals(1, counter.getCount());
    }

    @Test
    public void testDecrement() {
        counter.decrement();
        assertEquals(-1, counter.getCount());
    }
}
