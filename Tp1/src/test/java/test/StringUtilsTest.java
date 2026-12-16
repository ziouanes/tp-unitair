package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import pack1.StringUtils;

class StringUtilsTest {

    @Test
    void test() {
        StringUtils stringUtils = new StringUtils();

        // Cas de Test 1 : comparer 2 chaînes, une en ordre normal et une inversée
        String input1 = "a";
        String expected1 = "a";
        String result1 = stringUtils.reverseString(input1);
        assertEquals(expected1, result1);

        // Cas de Test 2 : chaîne vide (la boucle n'est jamais exécutée)
        assertEquals("", stringUtils.reverseString(""));

        // Cas de Test 3 : un seul caractère (la boucle s'exécute une seule fois)
        assertEquals("a", stringUtils.reverseString("a"));

        // Cas de Test 4 : caractères spéciaux
        assertEquals("$#@ !?&*", stringUtils.reverseString("*&?! @#$"));
    }
}
