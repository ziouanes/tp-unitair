package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import pack1.Calcul;
import pack1.Personne;

/**
 * Exercice 5 : tests boîte blanche de Calcul.calculIMC.
 * Chaque branche du if/else est couverte, plus les valeurs limites
 * (18.5, 25, 30, 35, 40) et les chemins d'erreur.
 */
class CalculTest {

    /** Construit une personne de taille 1 m : l'IMC est alors égal au poids. */
    private static Personne avecIMC(double imc) {
        return new Personne("test", "Test", imc, 1.0);
    }

    @Test
    void testValeurIMC() {
        Personne p = new Personne("hamza", "ziouane", 70, 1.86);
        assertEquals(20.233, Calcul.valeurIMC(p), 0.001);
    }

    @ParameterizedTest(name = "Test 1")
    @DisplayName("Une valeur par branche")
    @CsvSource({
        "15,   Insuffisance pondérale (maigreur)",
        "22,   Corpulence normale",
        "27,   Surpoids",
        "32,   Obésité modérée",
        "37,   Obésité sévère",
        "45,   Obésité morbide ou massive"
    })
    void testChaqueBranche(double imc, String attendu) {
        assertEquals(attendu, Calcul.calculIMC(avecIMC(imc)));
    }

    @ParameterizedTest(name = "Test 2")
    @DisplayName("Valeurs limites (bornes des conditions)")
    @CsvSource({
        "18.49, Insuffisance pondérale (maigreur)",
        "18.5,  Corpulence normale",
        "24.99, Corpulence normale",
        "25,    Surpoids",
        "29.99, Surpoids",
        "30,    Obésité modérée",
        "34.99, Obésité modérée",
        "35,    Obésité sévère",
        "39.99, Obésité sévère",
        "40,    Obésité morbide ou massive"
    })
    void testValeursLimites(double imc, String attendu) {
        assertEquals(attendu, Calcul.calculIMC(avecIMC(imc)));
    }

    @Test
    void testPersonneReelle() {
        Personne p = new Personne("Alami", "Sara", 70, 1.75); // IMC ≈ 22.86
        assertEquals(Calcul.NORMAL, Calcul.calculIMC(p));
    }

    @Test
    void testPersonneNull() {
        assertThrows(IllegalArgumentException.class, () -> Calcul.calculIMC(null));
    }

    @Test
    void testTailleZero() {
        Personne p = new Personne("A", "B", 70, 0);
        assertThrows(IllegalArgumentException.class, () -> Calcul.calculIMC(p));
    }

    @Test
    void testTailleNegative() {
        Personne p = new Personne("A", "B", 70, -1.7);
        assertThrows(IllegalArgumentException.class, () -> Calcul.calculIMC(p));
    }

    @Test
    void testPoidsNegatif() {
        Personne p = new Personne("A", "B", -5, 1.7);
        assertThrows(IllegalArgumentException.class, () -> Calcul.calculIMC(p));
    }
}
