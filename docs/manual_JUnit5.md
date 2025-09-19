# Manual de Uso de JUnit 5

## Índice

1. Introducción  
2. Declaración en `pom.xml`  
3. Anotaciones comunes de JUnit 5  
4. Diseño de los casos de prueba  
   1. Casos aislados / atómicos  
   2. Casos parametrizados  
5. Asserts básicos  
6. Recursos adicionales

---

## 1. Introducción

JUnit 5 (también conocido como **JUnit Jupiter**) es la versión moderna de JUnit destinada a Java 8+ (y funciona muy bien con JDK 11, 17, etc.).  
Ofrece:

- nuevas anotaciones,  
- pruebas parametrizadas,  
- extensibilidad mediante extensiones,  
- mayor integración con herramientas modernas de construcción (Maven, Gradle), IDEs actuales, etc.

---

## 2. Declaración en `pom.xml`

Para usar JUnit 5 en un proyecto Maven, necesitas declarar las dependencias adecuadas (API, Engine, params si usas tests parametrizados) y asegurarte de que el plugin `maven-surefire-plugin` (o equivalente) ejecuta las pruebas en el test classpath.

Ejemplo:

```xml
<project>
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.ejemplo</groupId>
  <artifactId>mi-proyecto</artifactId>
  <version>1.0.0</version>

  <properties>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
    <junit.jupiter.version>5.10.2</junit.jupiter.version>
  </properties>

  <dependencies>
    <!-- JUnit Jupiter API: anotaciones, assertions -->
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter-api</artifactId>
      <version>${junit.jupiter.version}</version>
      <scope>test</scope>
    </dependency>

    <!-- Motor de ejecución (Engine) de JUnit Jupiter -->
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter-engine</artifactId>
      <version>${junit.jupiter.version}</version>
      <scope>test</scope>
    </dependency>

    <!-- Parámetros para pruebas parametrizadas -->
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter-params</artifactId>
      <version>${junit.jupiter.version}</version>
      <scope>test</scope>
    </dependency>
  </dependencies>

  <build>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-surefire-plugin</artifactId>
        <version>3.1.2</version>
        <configuration>
          <useModulePath>false</useModulePath> <!-- opcional, depende del proyecto -->
        </configuration>
      </plugin>
    </plugins>
  </build>
</project>
```

---

## 3. Anotaciones comunes de JUnit 5

- `@Test`: marca un método como test unitario.  
- `@ParameterizedTest`: permite ejecutar la prueba varias veces con distintos parámetros.  
- `@ValueSource`, `@CsvSource`, `@MethodSource`: fuentes para los valores en pruebas parametrizadas.  
- `@BeforeEach`, `@AfterEach`: se ejecutan antes/después de cada prueba.  
- `@BeforeAll`, `@AfterAll`: se ejecutan una sola vez al inicio/final de la clase de pruebas. Es `static` salvo que uses `@TestInstance(Lifecycle.PER_CLASS)`.  
- `@DisplayName`: permite dar nombres legibles o descriptivos a métodos/clases de prueba.  
- `@Tag`: para etiquetar pruebas.  
- `@Disabled`: para deshabilitar pruebas temporalmente.  
- `@Nested`: clases internas de prueba para organizar lógicamente grupos de pruebas.  
- `@TestInstance(Lifecycle.PER_CLASS)`: permite usar métodos `@BeforeAll` / `@AfterAll` no estáticos, compartiendo instancia de prueba.

---

## 4. Diseño de los casos de prueba

### 4.1 Casos aislados / atómicos

Cada prueba debe probar **una única unidad de comportamiento** con un escenario concreto. Separadas, independientes, claras.

Consejos:

- Nombres descriptivos: estilo `given_X_when_Y_then_Z`.  
- Sólo una afirmación principal (`assert`) si es posible. Si necesitas varias afirmaciones relacionadas, usa `assertAll`.  
- No depender del orden de ejecución.  
- No compartir estado mutable entre tests salvo que se restablezca en `@BeforeEach`.

Ejemplos:

```java
@Test
void given_two_positive_numbers_when_add_then_return_sum() {
    Calculator calc = new Calculator();
    int result = calc.add(2, 3);
    assertEquals(5, result);
}

@Test
void given_divisor_zero_when_divide_then_throw_exception() {
    Calculator calc = new Calculator();
    assertThrows(ArithmeticException.class, () -> calc.divide(5, 0));
}
```

### 4.2 Casos parametrizados

Reusar pruebas para múltiples conjuntos de datos:

```java
@ParameterizedTest
@CsvSource({
  "hello, HELLO",
  "world, WORLD",
  "JUnit, JUNIT"
})
void toUpperCase_should_convert_to_upper(String input, String expected) {
    assertEquals(expected, input.toUpperCase());
}
```

Con `@MethodSource` para situaciones más complejas:

```java
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

static Stream<Arguments> provideNumbersForIsEven() {
    return Stream.of(
        Arguments.of(2, true),
        Arguments.of(3, false),
        Arguments.of(0, true),
        Arguments.of(-4, true)
    );
}

@ParameterizedTest
@MethodSource("provideNumbersForIsEven")
void isEven_should_return_expected(int number, boolean expected) {
    assertEquals(expected, MyUtils.isEven(number));
}
```

---

## 5. Asserts básicos

Aquí tienes los asserts más utilizados, qué hacen, cuándo usarlos y ejemplos concretos.

| Aserción | Qué comprueba | Ejemplo de uso |
|---|------------------|------------------|
| `assertEquals(expected, actual)` | Que `actual` sea igual a `expected`. | `assertEquals(5, calc.add(2,3));` |
| `assertNotEquals(unexpected, actual)` | Que `actual` no sea igual a `unexpected`. | `assertNotEquals(0, list.size());` |
| `assertTrue(condition)` | Que la condición booleana sea `true`. | `assertTrue(user.isActive());` |
| `assertFalse(condition)` | Que la condición booleana sea `false`. | `assertFalse(user.hasErrors());` |
| `assertNull(object)` | Que el objeto sea `null`. | `assertNull(config.getValue("no_existe"));` |
| `assertNotNull(object)` | Que el objeto no sea `null`. | `assertNotNull(resultado);` |
| `assertSame(expected, actual)` | Que referencien el mismo objeto (`==`). | `assertSame(instanceSingleton, Singleton.getInstance());` |
| `assertNotSame(unexpected, actual)` | Que no sean la misma instancia. | `assertNotSame(obj1, obj2);` |
| `assertArrayEquals(expectedArray, actualArray)` | Comparar arrays elemento a elemento. | `assertArrayEquals(new int[]{1,2,3}, arr);` |
| `assertThrows(ExceptionClass.class, executable)` | Verificar que se lance una excepción concreta. | `assertThrows(IllegalArgumentException.class, () -> foo(null));` |
| `assertDoesNotThrow(executable)` | Verificar que no lance excepción. | `assertDoesNotThrow(() -> parser.parse("texto valido"));` |
| `assertAll(...)` | Agrupar varias aserciones para ejecutarlas todas y reportar todos los fallos. | ```java
assertAll("Persona valida",
  () -> assertEquals("Juan", p.getNombre()),
  () -> assertTrue(p.getEdad() > 0)
);``` |

---

## 6. Recursos adicionales

- Guía oficial de JUnit 5: [JUnit 5 User Guide](https://docs.junit.org/current/user-guide/)  
