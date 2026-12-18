# TP 3: White-Box Unit Testing with JUnit 5

Lab coursework on white-box (structural) unit testing in Java. The repository contains every exercise of the lab (exercises 1 to 5) as a multi-module **Maven** project, with the classes under test and their JUnit 5 test suites. The lab statement is included as `TP 3 Test unitaires Boite blanche.pdf`.

## What It Covers

- Writing white-box tests that cover every statement, every branch and every loop path (0, 1 and many iterations)
- Testing boundary values of conditions (`<` versus `<=`)
- JUnit 5 lifecycle annotations: `@BeforeEach`, `@AfterEach`, `@BeforeAll`, `@AfterAll`
- Repeated, disabled and parameterized tests (`@RepeatedTest`, `@Disabled`, `@ParameterizedTest`, `@ValueSource`, `@CsvSource`)
- Performance checks with `@Timeout` and `assertTimeout`
- Exception testing with `assertThrows`

## Tech Stack

- Java 17
- Maven (multi-module build)
- JUnit 5.11.4 (Jupiter, managed through the `junit-bom`)
- Maven Surefire Plugin 3.5.2 (configured to print the tests' `System.out` output in the console)

## Project Structure

```
tp-unitair/
├── pom.xml                  # Parent POM (JUnit 5.11, Java 17), modules Tp1 and Tp2
├── TP 3 Test unitaires Boite blanche.pdf
├── Tp1/                     # Exercises 1, 2, 3 and 5
│   └── src/
│       ├── main/java/pack1/   CalculMoyenne, StringUtils, GestionListe, Personne, Calcul
│       └── test/java/test/    CalculMoyenneTest, StringUtilsTest, GestionListeTest, CalculTest
└── Tp2/                     # Exercise 4
    ├── src/
    │   ├── main/java/pack1/   Counter
    │   └── test/java/test/    CounterTest, CounterRepeatedTest, CounterDisabledTest,
    │                          CounterParameterizedTest
    └── exemples-erreur/       CounterTestBeforeAll.java (intentionally kept out of the build)
```

The `pack1` (production code) and `test` (tests) packages required by the lab statement are kept. Maven replaces the Eclipse setup: `src/main/java` holds the production code and `src/test/java` holds the tests.

## Getting Started

### Prerequisites

- JDK 17 or newer
- Maven 3.9

Check your setup with `mvn -v`; it must report Java 17 or newer (not Java 8).

### Run the tests

From the project root:

```bash
# Compile and run all tests (Tp1 + Tp2)
mvn test
```

### Useful commands

| Goal | Command |
|---|---|
| Run the Tp1 tests only | `mvn test -pl Tp1` |
| Run the Tp2 tests only | `mvn test -pl Tp2` |
| Run a single test class | `mvn test -pl Tp2 -Dtest=CounterTest` |
| Run a single test method | `mvn test -pl Tp1 -Dtest=GestionListeTest#testRetirerDoublonsListeVide` |

In VS Code (with the Extension Pack for Java) you can also run a test from the run icon next to the method or from the **Testing** panel.

## Reminder: White-Box Testing

A **white-box** (structural) test is written **by reading the source code**. Test cases are chosen to cover:

- **every statement** (statement coverage),
- **every branch** of every `if`, both true and false (branch coverage),
- **every path** through loops: 0 iterations, 1 iteration, several iterations,
- the **boundary values** of conditions (`<` versus `<=`).

A **black-box** test, by contrast, only looks at the specification (inputs and outputs).

## Exercise 1: `CalculMoyenne`

```java
if (liste == null || liste.size() == 0) return 0;   // branch A
for (int nombre : liste) somme += nombre;            // loop
return (double) somme / liste.size();
```

| Test | Path covered | Expected |
|---|---|---|
| `testCalculeMoyenneVrai`: [10, 20, 30] | condition false, loop runs several times | 20 |
| `testCalculeMoyenneListVide`: [] | `liste.size()==0` true, branch A | 0 |
| `testCalculeMoyenneListNull`: null | `liste == null` true (short-circuit of `\|\|`), branch A | 0 |
| `testCalculeMoyenneElementUnique`: [42] | loop runs exactly once | 42 |
| `testCalculeMoyennePerformance`: 1..2000 | performance, `assertTimeout(100 ms)` | 1000.5 |

The null and empty tests cover **both operands** of the `||`. The null test also checks that no `NullPointerException` is thrown.

## Exercise 2: `StringUtils.reverseString`

The four cases live in **a single method** `test()`, as required by the lab:

| Case | Input | Expected | `for` loop coverage |
|---|---|---|---|
| 1 | `"Hello"` | `"olleH"` | several iterations |
| 2 | `""` | `""` | **0 iterations** (`i = -1`, the condition is false from the start) |
| 3 | `"a"` | `"a"` | **1 iteration** |
| 4 | `"*&?! @#$"` | `"$#@ !?&*"` | special characters and a space |

Note: with `null`, the method throws a `NullPointerException` (`input.length()`). The lab does not ask for it, but a white-box review reveals this unhandled path.

Drawback of a single method: if case 1 fails, cases 2 to 4 are not executed. `assertAll(...)` or separate methods avoid this problem.

## Exercise 3: `GestionListe.retirerDoublons`

| Test | Input | Expected |
|---|---|---|
| `testRetirerDoublonsCasDeBase` | [1, 2, 2, 3, 1, 4, 4, 4] | [1, 2, 3, 4] |
| `testRetirerDoublonsListeVide` | [] | [] (no loop is executed) |
| `testRetirerDoublonsSansDoublons` | [5, 3, 8, 1] | unchanged (the `if` is never true) |
| `testRetirerDoublonsPerformance` | 10,000 elements (`i % 1000`) | 1000 elements, in under 1000 ms |

- The base case contains **consecutive** duplicates (`4, 4, 4`). It checks that the `j--` after `remove(j)` works: without it, an element would be skipped.
- **Warning:** the default unit of `@Timeout` is the **second**. The `@Timeout(1000)` from the lab statement therefore allows 1000 s (about 16 minutes), not 1 s. The project uses `@Timeout(value = 1000, unit = TimeUnit.MILLISECONDS)` for a real one-second limit.
- The `System.out.println` from the lab statement was removed: it would print 10,000 lines and slow the test down.
- The algorithm is **O(n²)** (nested loops, and `remove` shifts the elements). A `LinkedHashSet` would do the same job in O(n).

## Exercise 4: `Counter` (module Tp2)

`Counter` exposes `increment()`, `decrement()`, `increment(int)`, `decrement(int)` and `getCount()`.

### Question 4: lifecycle annotations (`CounterTest`)

- `@BeforeEach` runs **before each** test and `@AfterEach` runs **after each** test.
- With `@BeforeEach`, every test gets a **fresh** `Counter` (count = 0), so `testIncrement` gets 1 and `testDecrement` gets -1 whatever the execution order. The tests are **independent**.
- JUnit 5 also creates a new instance of the test class for every test method (`PER_METHOD` lifecycle).

### Questions 5 and 6: replacing them with `@BeforeAll` / `@AfterAll`

File: `Tp2/exemples-erreur/CounterTestBeforeAll.java`. It is kept outside `src/` because it makes JUnit fail on purpose. To run it:

```bash
cp Tp2/exemples-erreur/CounterTestBeforeAll.java Tp2/src/test/java/test/
mvn test -pl Tp2 -Dtest=CounterTestBeforeAll

# Remove the file afterwards, otherwise every following build fails
rm Tp2/src/test/java/test/CounterTestBeforeAll.java
```

JUnit reports that a `@BeforeAll` method must be `static` unless the test class is annotated with `@TestInstance(Lifecycle.PER_CLASS)`.

**Explanation:**

- `@BeforeAll` / `@AfterAll` run **only once** for the whole class, before JUnit creates an instance of the test class.
- Since there is no object yet, the method must be **`static`**.
- Here `setUp()` is not static, so JUnit rejects the class and **no test is executed**.

**Two possible fixes:**

1. Declare `static void setUp()` / `static void tearDown()` and a `static Counter counter`. The counter is then **shared** between tests: after `increment` then `decrement`, the values are no longer 1 and -1, and one of the tests fails depending on the order. The tests are no longer independent.
2. Annotate the class with `@TestInstance(TestInstance.Lifecycle.PER_CLASS)`: a single instance is used for all tests, with the same shared-state problem.

This is why `@BeforeEach` is the right choice for an object that the tests modify.

### Question 7: `@RepeatedTest(2)` (`CounterRepeatedTest`)

- `@RepeatedTest(2)` runs `testIncrement` **twice**, and the extra `@Test` on the same method runs it **a third time**, so there are 4 executions in total (3 increments and 1 decrement).
- JUnit prints a **WARNING** about competing annotations: `@Test` and `@RepeatedTest` should not be placed on the same method, because `@RepeatedTest` is already a test. `@Test` should be removed.
- `@BeforeEach` / `@AfterEach` run around **each repetition**: the counter starts again from 0 every time and the result is always 1.

### Part 2, question 1: `@Disabled` (`CounterDisabledTest`)

`@Disabled` **turns the test off**. JUnit discovers it but does not run it: `@BeforeEach` / `@AfterEach` do not run for it either, and it is reported as **Skipped**. The message passed to `@Disabled("...")` explains why.

### Part 2, questions 2 and 3: `increment(int)` / `decrement(int)` with `@ParameterizedTest`

```java
@ParameterizedTest
@ValueSource(ints = {0, 1, 5, 100, -3})
void testIncrementNbr(int nbr) {
    counter.increment(nbr);
    assertEquals(nbr, counter.getCount());
}
```

`@ValueSource` provides a list of values and the test runs **once per value** (5 + 5 = 10 executions). This covers 0, a positive value, a large value and a negative value without duplicating code.

## Exercise 5: `Personne` and `Calcul.calculIMC`

`Personne(nom, prenom, poids, taille)` has getters, setters and two constructors (empty and full).

`Calcul.calculIMC(Personne)` computes the BMI as `poids / (taille * taille)` and returns the WHO interpretation:

| BMI | Interpretation |
|---|---|
| < 18.5 | Underweight |
| 18.5 to < 25 | Normal weight |
| 25 to < 30 | Overweight |
| 30 to < 35 | Moderate obesity |
| 35 to < 40 | Severe obesity |
| >= 40 | Morbid (massive) obesity |

The method returns the French labels defined as constants in `Calcul` (for example `Corpulence normale` or `Surpoids`).

Design choice: `null`, a height <= 0 or a weight <= 0 throw an `IllegalArgumentException`. Without this check, a height of 0 would return `Infinity` (division by zero on `double` values).

### Question 3: white-box test scenarios

The code contains **2 error checks** and a chain of **6 `if / else if` branches**. The scenarios cover every branch and every boundary:

| # | Scenario | Data (height = 1 m, so BMI = weight) | Expected |
|---|---|---|---|
| S1 | `null` person | `null` | `IllegalArgumentException` |
| S2 | Height = 0 | weight 70, height 0 | `IllegalArgumentException` |
| S3 | Negative height | height -1.7 | `IllegalArgumentException` |
| S4 | Negative weight | weight -5 | `IllegalArgumentException` |
| S5 | Branch 1: underweight | 15 | Underweight |
| S6 | Branch 2: normal | 22 | Normal |
| S7 | Branch 3: overweight | 27 | Overweight |
| S8 | Branch 4: moderate obesity | 32 | Moderate |
| S9 | Branch 5: severe obesity | 37 | Severe |
| S10 | Branch 6 (`else`): morbid | 45 | Morbid |
| S11 | Boundaries: just below / at each threshold | 18.49 / 18.5, 24.99 / 25, 29.99 / 30, 34.99 / 35, 39.99 / 40 | lower / upper category |
| S12 | Real case | 70 kg, 1.75 m (BMI about 22.86) | Normal |

The **boundary values** (S11) catch a `<` written instead of `<=`. For example, a BMI of exactly 25 must return "Overweight", not "Normal weight".

### Question 4: implementation

See `Tp1/src/test/java/test/CalculTest.java`. It uses `@ParameterizedTest` + `@CsvSource` (value and expected result pairs) for the branches and boundaries, and `assertThrows` for the error paths.

## JUnit 5 Annotations Used

| Annotation | Purpose |
|---|---|
| `@Test` | Marks a test method |
| `@BeforeEach` / `@AfterEach` | Runs before / after **each** test |
| `@BeforeAll` / `@AfterAll` | Runs once before / after **all** tests (`static` method) |
| `@RepeatedTest(n)` | Repeats the test n times |
| `@Disabled` | Disables a test (reported as Skipped) |
| `@ParameterizedTest` | Runs a test for several data sets |
| `@ValueSource` | Provides a list of simple values |
| `@CsvSource` | Provides rows of several values (input, expected) |
| `@Timeout` | Fails if the test exceeds the given duration |
| `assertEquals`, `assertTrue`, `assertThrows`, `assertTimeout` | Assertions |
