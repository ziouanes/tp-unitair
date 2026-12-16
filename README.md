# TP 3 : Tests boîte blanche – Tests unitaires (JUnit 5)

Ce projet contient tout le TP (exercices 1 à 5) sous forme de projet **Maven**, exécuté en local.

**Prérequis :** un JDK 17 ou plus récent et Maven 3.9. Vérifier avec `mvn -v`, qui doit indiquer
« Java version: 17 » ou plus (pas Java 8).

---

## 1. Démarrage rapide

Dans un terminal ouvert dans le dossier `tp unitair` :

```bash
# Compiler et lancer tous les tests (Tp1 + Tp2)
mvn test
```

Résultat attendu :

```
Tp1 ... Tests run: 32, Failures: 0, Errors: 0, Skipped: 0
Tp2 ... Tests run: 20, Failures: 0, Errors: 0, Skipped: 1
BUILD SUCCESS
```

### Commandes utiles

| But | Commande |
|---|---|
| Tests de Tp1 uniquement | `mvn test -pl Tp1` |
| Tests de Tp2 uniquement | `mvn test -pl Tp2` |
| Une seule classe de test | `mvn test -pl Tp2 -Dtest=CounterTest` |
| Une seule méthode de test | `mvn test -pl Tp1 -Dtest=GestionListeTest#testRetirerDoublonsListeVide` |
| Démo de l'erreur `@BeforeAll` (Ex. 4, Q5–6) | voir [section 7](#questions-5-et-6--remplacer-par-beforeall--afterall) |

Dans VS Code (avec l'« Extension Pack for Java »), on peut aussi lancer un test avec l'icône ▶
à côté de la méthode, ou depuis le panneau **Testing**.

---

## 2. Structure du projet

```
tp unitair/
├── pom.xml                  # POM parent (JUnit 5.11, Java 17), modules Tp1 et Tp2
├── Tp1/                     # Exercices 1, 2, 3 et 5
│   └── src/
│       ├── main/java/pack1/   CalculMoyenne, StringUtils, GestionListe, Personne, Calcul
│       └── test/java/test/    CalculMoyenneTest, StringUtilsTest, GestionListeTest, CalculTest
└── Tp2/                     # Exercice 4
    ├── src/
    │   ├── main/java/pack1/   Counter
    │   └── test/java/test/    CounterTest, CounterRepeatedTest, CounterDisabledTest,
    │                          CounterParameterizedTest
    └── exemples-erreur/       CounterTestBeforeAll.java (volontairement hors du build)
```

Les packages `pack1` (code) et `test` (tests) demandés dans le sujet sont respectés.
Maven remplace Eclipse : `src/main/java` = code de production, `src/test/java` = tests.

---

## 3. Rappel : le test boîte blanche

Un test **boîte blanche** (structurel) s'écrit **en lisant le code source**. On choisit les cas
de test pour couvrir :

- **chaque instruction** (couverture des instructions),
- **chaque branche** de chaque `if` : vrai et faux (couverture des branches),
- **chaque chemin** dans les boucles : 0 tour, 1 tour, plusieurs tours,
- les **valeurs limites** des conditions (`<` contre `<=`).

À l'inverse, le test **boîte noire** ne regarde que la spécification (entrées et sorties).

---

## 4. Exercice 1 : `CalculMoyenne`

```java
if (liste == null || liste.size() == 0) return 0;   // branche A
for (int nombre : liste) somme += nombre;            // boucle
return (double) somme / liste.size();
```

| Test | Chemin couvert | Attendu |
|---|---|---|
| `testCalculeMoyenneVrai` : [10, 20, 30] | condition fausse, boucle sur plusieurs tours | 20 |
| `testCalculeMoyenneListVide` : [] | `liste.size()==0` vrai, branche A | 0 |
| `testCalculeMoyenneListNull` : null | `liste == null` vrai (court-circuit du `\|\|`), branche A | 0 |
| `testCalculeMoyenneElementUnique` : [42] | boucle sur 1 seul tour | 42 |
| `testCalculeMoyennePerformance` : 1..2000 | performance, `assertTimeout(100 ms)` | 1000.5 |

Les tests null et vide couvrent les **deux opérandes** du `||`. Le test null vérifie aussi
qu'il n'y a pas de `NullPointerException`.

---

## 5. Exercice 2 : `StringUtils.reverseString`

Les 4 cas sont dans **une seule méthode** `test()`, comme demandé :

| Cas | Entrée | Attendu | Couverture de la boucle `for` |
|---|---|---|---|
| 1 | `"Hello"` | `"olleH"` | plusieurs tours |
| 2 | `""` | `""` | **0 tour** (`i = -1`, la condition est fausse dès le départ) |
| 3 | `"a"` | `"a"` | **1 tour** |
| 4 | `"*&?! @#$"` | `"$#@ !?&*"` | caractères spéciaux et espace |

> Remarque : avec `null`, la méthode lève une `NullPointerException` (`input.length()`).
> Le sujet ne le demande pas, mais un test boîte blanche révèle ce chemin non géré.

Inconvénient d'une seule méthode : si le cas 1 échoue, les cas 2 à 4 ne sont pas exécutés.
`assertAll(...)` ou des méthodes séparées évitent ce problème.

---

## 6. Exercice 3 : `GestionListe.retirerDoublons`

| Test | Entrée | Attendu |
|---|---|---|
| `testRetirerDoublonsCasDeBase` | [1, 2, 2, 3, 1, 4, 4, 4] | [1, 2, 3, 4] |
| `testRetirerDoublonsListeVide` | [] | [] (aucune boucle exécutée) |
| `testRetirerDoublonsSansDoublons` | [5, 3, 8, 1] | inchangée (le `if` n'est jamais vrai) |
| `testRetirerDoublonsPerformance` | 10 000 éléments (`i % 1000`) | 1000 éléments, en moins de 1000 ms |

- Le cas de base contient des doublons **consécutifs** (`4, 4, 4`). Il vérifie que le `j--`
  après `remove(j)` fonctionne : sans lui, un élément serait sauté.
- **Attention :** l'unité par défaut de `@Timeout` est la **seconde**. Le `@Timeout(1000)` du sujet
  autorise donc 1000 s (≈ 16 min), pas 1 s. Le projet utilise
  `@Timeout(value = 1000, unit = TimeUnit.MILLISECONDS)` pour une vraie limite d'une seconde.
- Le `System.out.println` du sujet a été retiré : il afficherait 10 000 lignes et ralentirait le test.
- L'algorithme est en **O(n²)** (double boucle et `remove` qui décale les éléments).
  Un `LinkedHashSet` ferait la même chose en O(n).

---

## 7. Exercice 4 : `Counter` (module Tp2)

### Question 4 : `@BeforeEach` / `@AfterEach` (`CounterTest`)

Console obtenue :

```
Initialisation du compteur...
Nettoyage du compteur...
Initialisation du compteur...
Nettoyage du compteur...
Tests run: 2, Failures: 0
```

**Explication :**
- `@BeforeEach` s'exécute **avant chaque** test et `@AfterEach` **après chaque** test.
- Avec 2 tests, on obtient donc 2 fois le couple « Initialisation / Nettoyage ».
- Chaque test reçoit un `Counter` **neuf** (count = 0). `testIncrement` obtient donc 1 et
  `testDecrement` obtient -1, quel que soit l'ordre d'exécution. Les tests sont **indépendants**.
- JUnit 5 crée aussi une nouvelle instance de la classe de test pour chaque méthode
  (cycle `PER_METHOD`).

### Questions 5 et 6 : remplacer par `@BeforeAll` / `@AfterAll`

Fichier : `Tp2/exemples-erreur/CounterTestBeforeAll.java`. Pour le lancer :

```bash
cp Tp2/exemples-erreur/CounterTestBeforeAll.java Tp2/src/test/java/test/
mvn test -pl Tp2 -Dtest=CounterTestBeforeAll

# Ensuite, retirer le fichier : sinon tous les builds suivants échouent
rm Tp2/src/test/java/test/CounterTestBeforeAll.java
```

Erreur obtenue (sortie réelle) :

```
org.junit.platform.commons.JUnitException: @BeforeAll method
'public void test.CounterTestBeforeAll.setUp()' must be static unless the test class
is annotated with @TestInstance(Lifecycle.PER_CLASS).
Tests run: 1, Failures: 0, Errors: 1
```

**Explication :**
- `@BeforeAll` / `@AfterAll` s'exécutent **une seule fois** pour toute la classe, avant que
  JUnit crée une instance de la classe de test.
- Comme il n'y a pas encore d'objet, la méthode doit être **`static`**.
- Ici `setUp()` n'est pas static, donc JUnit refuse la classe et **aucun test n'est exécuté**.

**Deux corrections possibles :**
1. Déclarer `static void setUp()` / `static void tearDown()` et `static Counter counter`.
   Le compteur est alors **partagé** entre les tests : après `increment` puis `decrement`, les valeurs
   ne sont plus 1 et -1 et un des tests échoue selon l'ordre. Les tests ne sont plus indépendants.
2. Annoter la classe avec `@TestInstance(TestInstance.Lifecycle.PER_CLASS)` : une seule instance
   pour tous les tests, avec le même problème d'état partagé.

C'est pourquoi `@BeforeEach` est le bon choix pour un objet que les tests modifient.

### Question 7 : `@RepeatedTest(2)` (`CounterRepeatedTest`)

Console obtenue :

```
WARNING: Possible configuration error: method [...testIncrement()] resulted in multiple
TestDescriptors [...]. This is typically the result of annotating a method with multiple
competing annotations such as @Test, @RepeatedTest, ...
Initialisation du compteur...
Test Incrémenter
Nettoyage du compteur...        ← 3 fois au total pour testIncrement
Initialisation du compteur...
Test Décrémenter
Nettoyage du compteur...
Tests run: 4, Failures: 0
```

**Explication :**
- `@RepeatedTest(2)` exécute `testIncrement` **2 fois**, et le `@Test` présent en plus l'exécute
  **une 3e fois**. Il y a donc **4 exécutions** (3 incrémentations et 1 décrémentation).
- JUnit affiche un **WARNING** : il ne faut pas mettre `@Test` et `@RepeatedTest` sur la même
  méthode, car `@RepeatedTest` est déjà un test. Il faut retirer `@Test`.
- `@BeforeEach` / `@AfterEach` s'exécutent autour de **chaque répétition** : le compteur repart à 0
  à chaque fois et le résultat vaut toujours 1.

### Partie 2, question 1 : `@Disabled` (`CounterDisabledTest`)

Console : seulement les lignes « Test Incrémenter », pas de « Test Décrémenter », et :

```
Tests run: 4, Failures: 0, Errors: 0, Skipped: 1
```

**Explication :** `@Disabled` **désactive** le test. JUnit le détecte mais ne l'exécute pas :
`@BeforeEach` / `@AfterEach` ne tournent pas non plus pour lui, et il est compté comme
**Skipped (ignoré)**. Le message passé à `@Disabled("...")` explique pourquoi.

### Partie 2, questions 2 et 3 : `increment(int)` / `decrement(int)` avec `@ParameterizedTest`

```java
@ParameterizedTest
@ValueSource(ints = {0, 1, 5, 100, -3})
void testIncrementNbr(int nbr) {
    counter.increment(nbr);
    assertEquals(nbr, counter.getCount());
}
```

`@ValueSource` fournit une liste de valeurs et le test s'exécute **une fois par valeur**
(5 + 5 = 10 exécutions). On teste ainsi 0, une valeur positive, une grande valeur et une valeur
négative sans dupliquer le code.

---

## 8. Exercice 5 : `Personne` et `Calcul.calculIMC`

`Personne(nom, prenom, poids, taille)` avec getters, setters et deux constructeurs (vide et complet).

`Calcul.calculIMC(Personne)` calcule `poids / (taille * taille)` et retourne l'interprétation de l'OMS :

| IMC | Interprétation |
|---|---|
| < 18,5 | Insuffisance pondérale (maigreur) |
| 18,5 à < 25 | Corpulence normale |
| 25 à < 30 | Surpoids |
| 30 à < 35 | Obésité modérée |
| 35 à < 40 | Obésité sévère |
| ≥ 40 | Obésité morbide ou massive |

Choix de conception : `null`, une taille ≤ 0 ou un poids ≤ 0 lèvent une `IllegalArgumentException`.
Sans cette vérification, une taille de 0 donnerait `Infinity` (division par zéro sur des `double`).

### Question 3 : scénarios de test boîte blanche

Le code contient **2 vérifications d'erreur** et une chaîne de **6 branches** `if / else if`.
Les scénarios couvrent chaque branche et chaque borne :

| # | Scénario | Donnée (taille = 1 m, donc IMC = poids) | Attendu |
|---|---|---|---|
| S1 | Personne `null` | `null` | `IllegalArgumentException` |
| S2 | Taille = 0 | poids 70, taille 0 | `IllegalArgumentException` |
| S3 | Taille négative | taille -1.7 | `IllegalArgumentException` |
| S4 | Poids négatif | poids -5 | `IllegalArgumentException` |
| S5 | Branche 1 : maigreur | 15 | Maigreur |
| S6 | Branche 2 : normal | 22 | Normale |
| S7 | Branche 3 : surpoids | 27 | Surpoids |
| S8 | Branche 4 : obésité modérée | 32 | Modérée |
| S9 | Branche 5 : obésité sévère | 37 | Sévère |
| S10 | Branche 6 (`else`) : morbide | 45 | Morbide |
| S11 | Bornes : juste sous / sur chaque seuil | 18.49 / 18.5, 24.99 / 25, 29.99 / 30, 34.99 / 35, 39.99 / 40 | catégorie inférieure / supérieure |
| S12 | Cas réel | 70 kg, 1,75 m (IMC ≈ 22,86) | Normale |

Les **valeurs limites** (S11) servent à détecter une erreur `<` à la place de `<=`.
Par exemple, IMC = 25 doit donner « Surpoids » et non « Corpulence normale ».

### Question 4 : implémentation

Voir `Tp1/src/test/java/test/CalculTest.java`. On utilise `@ParameterizedTest` + `@CsvSource`
(paires valeur → résultat attendu) et `assertThrows` pour les erreurs : **22 tests**, tous réussis.

---

## 9. Récapitulatif des annotations JUnit 5 utilisées

| Annotation | Rôle |
|---|---|
| `@Test` | Marque une méthode de test |
| `@BeforeEach` / `@AfterEach` | Avant / après **chaque** test |
| `@BeforeAll` / `@AfterAll` | Une fois avant / après **tous** les tests (méthode `static`) |
| `@RepeatedTest(n)` | Répète le test n fois |
| `@Disabled` | Désactive un test (compté comme Skipped) |
| `@ParameterizedTest` | Test exécuté pour plusieurs jeux de données |
| `@ValueSource` | Fournit une liste de valeurs simples |
| `@CsvSource` | Fournit des lignes de plusieurs valeurs (entrée, attendu) |
| `@Timeout` | Échoue si le test dépasse la durée |
| `assertEquals`, `assertTrue`, `assertThrows`, `assertTimeout` | Vérifications |
