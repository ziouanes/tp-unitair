package test;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import pack1.CalculMoyenne;

class CalculMoyenneTest {

    // Test du chemin de base : liste contenant des valeurs positives
    @Test
    void testCalculeMoyenneVrai() {
        List<Integer> l = new ArrayList<>();
        l.add(10); l.add(20); l.add(30);
        assertEquals(20, CalculMoyenne.calculeMoyenne(l));
    }

    // Test de la liste vide : doit retourner 0
    @Test
    void testCalculeMoyenneListVide() {
        assertEquals(0, CalculMoyenne.calculeMoyenne(new ArrayList<>()));
    }

    // Test de la liste null : doit retourner 0
    @Test
    void testCalculeMoyenneListNull() {
        assertEquals(0, CalculMoyenne.calculeMoyenne(null));
    }

    // Test de la liste avec un seul élément
    @Test
    void testCalculeMoyenneElementUnique() {
        assertEquals(42, CalculMoyenne.calculeMoyenne(List.of(42)));
    }

    // Test de performance : 2000 nombres, calcul en moins de 100 ms
    @Test
    void testCalculeMoyennePerformance() {
        List<Integer> l = new ArrayList<>();
        for (int i = 1; i <= 2000; i++) {
            l.add(i);
        }
        double resultat = assertTimeout(Duration.ofMillis(100),
                () -> CalculMoyenne.calculeMoyenne(l));
        assertEquals(1000.5, resultat);
    }
}
