package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import pack1.Counter;

/** Exercice 4 – partie 2, question 3 : @ParameterizedTest + @ValueSource */
public class CounterParameterizedTest {
    private Counter counter;

    @BeforeEach
    public void setUp() {
        counter = new Counter();
    }

    @ParameterizedTest(name = "increment({0}) -> {0}")
    @ValueSource(ints = {0, 1, 5, 100, -3})
    public void testIncrementNbr(int nbr) {
        counter.increment(nbr);
        assertEquals(nbr, counter.getCount());
    }

    @ParameterizedTest(name = "decrement({0}) -> -{0}")
    @ValueSource(ints = {0, 1, 5, 100, -3})
    public void testDecrementNbr(int nbr) {
        counter.decrement(nbr);
        assertEquals(-nbr, counter.getCount());
    }
}
