# BYT Assignment 9 — Calculator Unit Testing

**Student:** Berke Aydin  
**Student ID:** s33909  
**Project:** `calculator-lab` (Java 17, Maven, JUnit 5)

## Project structure

```text
pom.xml
src/
  main/java/calculator/Calculator.java
  test/java/calculator/CalculatorTest.java
```

The `Calculator` implementation retains the original package name and method signatures.
The unit tests cover all seven methods and test typical values, signs, zero, fractions,
negative powers, invalid arguments, and the 20!/21! `long` boundary. Each test includes
a comment explaining its purpose. The tests use `@BeforeEach`, `@Test`,
`@ParameterizedTest` and `assertThrows`.

## Run

Open this directory in IntelliJ IDEA as a Maven project (select the directory
containing `pom.xml`). Wait for Maven dependencies to load, then run
`src/test/java/calculator/CalculatorTest.java`.

Or, with Java 17+ and Maven installed:

```bash
mvn test
```

The instructor's `CalculatorReferenceTest.java` was used for local validation but
is **not** included, as instructed. The intentionally buggy Calculator was also
used only to check how well these tests detect defects; it is **not** included.
