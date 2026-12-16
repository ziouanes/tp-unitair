package test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import pack1.GestionListe;

class GestionListeTest {

    // Cas de Test 1 : liste avec doublons -> les doublons sont supprimés
    @Test
    public void testRetirerDoublonsCasDeBase() {
        GestionListe gestionListe = new GestionListe();
        ArrayList<Integer> liste = new ArrayList<>(List.of(1, 2, 2, 3, 1, 4, 4, 4));
        gestionListe.retirerDoublons(liste);
        assertEquals(List.of(1, 2, 3, 4), liste);
    }

    // Cas de Test 2 : liste vide -> reste vide, pas d'exception
    @Test
    public void testRetirerDoublonsListeVide() {
        GestionListe gestionListe = new GestionListe();
        ArrayList<Integer> liste = new ArrayList<>();
        gestionListe.retirerDoublons(liste);
        assertTrue(liste.isEmpty());
    }

    // Cas de Test 3 : liste sans doublons -> non modifiée
    @Test
    public void testRetirerDoublonsSansDoublons() {
        GestionListe gestionListe = new GestionListe();
        ArrayList<Integer> liste = new ArrayList<>(List.of(5, 3, 8, 1));
        gestionListe.retirerDoublons(liste);
        assertEquals(List.of(5, 3, 8, 1), liste);
    }

    // Cas de Test 4 : performance, 10000 éléments en moins de 1000 ms
    // (attention : @Timeout(1000) du sujet = 1000 SECONDES, unité par défaut)
    // (le System.out.println du sujet est retiré : il compterait dans le timeout
    //  et inonderait la console de 10000 lignes)
    @Test
    @Timeout(value = 1000, unit = TimeUnit.MILLISECONDS)
    public void testRetirerDoublonsPerformance() {
        GestionListe gestionListe = new GestionListe();
        ArrayList<Integer> liste = new ArrayList<>();
        for (int i = 0; i < 10000; i++) {
            liste.add(i % 1000);
        }
        gestionListe.retirerDoublons(liste);
        assertEquals(1000, liste.size());
    }
}
