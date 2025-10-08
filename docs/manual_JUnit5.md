# Manual de Uso de JUnit 5

## Índice

- [1. Introducción](#1-introducción)
- [2. Declaración en pom.xml](#2-declaración-en-pomxml)
- [3. Anotaciones comunes de JUnit 5](#3-anotaciones-comunes-de-junit-5)
  - [3.1 Ejemplos prácticos de uso de anotaciones](#31-ejemplos-prácticos-de-uso-de-anotaciones)
    - [@BeforeAll](#beforeall)
    - [@BeforeEach](#beforeeach)
    - [@ParameterizedTest](#parameterizedtest)
    - [@CsvSource](#csvsource)
    - [@MethodSource](#methodsource)
- [4. Diseño de los casos de prueba](#4-diseño-de-los-casos-de-prueba)
  - [4.1 Casos aislados / atómicos](#41-casos-aislados--atómicos)
  - [4.2 Casos parametrizados](#42-casos-parametrizados)
- [5. Asertos básicos](#5-asertos-básicos)
  - [¿Qué se pretende con los asertos?](#qué-se-pretende-con-los-asertos)
  - [Principios de uso](#principios-de-uso)
- [6. Asertos para métodos que lanzan excepciones](#6-asertos-para-métodos-que-lanzan-excepciones)
  - [6.1 Cuando se espera que se lance una excepción](#61-cuando-se-espera-que-se-lance-una-excepción)
  - [6.2 Cuando no se espera ninguna excepción](#62-cuando-no-se-espera-ninguna-excepción)
  - [6.3 Buenas prácticas](#63-buenas-prácticas)
- [7. Mensajes personalizados en los asertos](#7-mensajes-personalizados-en-los-asertos)
  - [Finalidad de la personalización](#finalidad-de-la-personalización)
  - [Forma de uso](#forma-de-uso)
  - [Ejemplos](#ejemplos)
- [8. Recursos adicionales](#8-recursos-adicionales)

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
- `@BeforeAll`, `@AfterAll`: se ejecutan una sola vez (al inicio o al final de la clase de pruebas). Son `static` salvo que uses `@TestInstance(Lifecycle.PER_CLASS)`.  
- `@DisplayName`: permite dar nombres legibles o descriptivos a métodos/clases de prueba.  
- `@Tag`: para etiquetar pruebas.  
- `@Disabled`: para deshabilitar pruebas temporalmente.  
- `@Nested`: clases internas de prueba para organizar lógicamente grupos de pruebas.  
- `@TestInstance(Lifecycle.PER_CLASS)`: permite usar métodos `@BeforeAll` / `@AfterAll` no estáticos, compartiendo instancia de prueba.

### 3.1 Ejemplos prácticos de uso de anotaciones

A continuación se muestran ejemplos sencillos de las anotaciones más utilizadas en JUnit 5 para configurar el entorno de pruebas y definir pruebas parametrizadas.

#### `@BeforeAll`
- Se ejecuta **una sola vez** antes de todos los tests de la clase.  
- Ideal para inicializar recursos globales (BD embebida, configuración externa).  
- Debe ser `static`, salvo que se use `@TestInstance(Lifecycle.PER_CLASS)`.

```java
@BeforeAll
static void initAll() {
    System.out.println("Inicialización global antes de todos los tests");
}
```

#### `@BeforeEach`
- Se ejecuta **antes de cada test individual**.  
- Se usa para preparar un estado limpio y evitar dependencias entre pruebas.

```java
@BeforeEach
void init() {
    calc = new Calculator(); // nuevo objeto para cada test
}
```

#### `@ParameterizedTest`
- Permite ejecutar el mismo método de test varias veces con **distintos parámetros**.  
- Necesita fuentes de datos como `@ValueSource`, `@CsvSource`, o `@MethodSource`.

#### `@CsvSource`
- Fuente de datos en formato CSV (valores separados por comas).  
- Útil para pruebas con múltiples combinaciones de entrada/salida.

```java
@ParameterizedTest
@CsvSource({
   "2, 3, 5",
   "10, 5, 15",
   "7, 8, 15"
})
void add_should_return_expected_sum(int a, int b, int expected) {
    Calculator calc = new Calculator();
    assertEquals(expected, calc.add(a, b));
}
```

#### `@MethodSource`
- Los parámetros de prueba provienen de un **método estático** que devuelve un `Stream<Arguments>`.  
- Útil para casos más complejos o dinámicos.

```java
static Stream<Arguments> provideNumbersForIsEven() {
    return Stream.of(
        Arguments.of(2, true),
        Arguments.of(3, false),
        Arguments.of(0, true)
    );
}

@ParameterizedTest
@MethodSource("provideNumbersForIsEven")
void isEven_should_return_expected(int number, boolean expected) {
    assertEquals(expected, MyUtils.isEven(number));
}
```

---

Con estas anotaciones se logra:  
- **Preparar correctamente el entorno de ejecución** (`@BeforeAll`, `@BeforeEach`).  
- **Definir pruebas más expresivas y robustas** con **datos variados** (`@ParameterizedTest` junto con `@CsvSource` o `@MethodSource`).

---

## 4. Diseño de los casos de prueba

### 4.1 Casos aislados / atómicos

Cada prueba debe probar **una única unidad de comportamiento** con un escenario concreto. Separadas, independientes, claras.

Consejos:

- Nombres descriptivos: estilo `test_given_X_when_Y_then_Z`.  
- Sólo una afirmación principal (`assert`) si es posible. Si necesitas varias afirmaciones relacionadas, usa `assertAll`.  
- No depender del orden de ejecución.  
- No compartir estado mutable entre tests salvo que se restablezca en `@BeforeEach`.

Ejemplos:

```java
@Test
void test_given_two_positive_numbers_when_add_then_return_sum() {
    Calculator calc = new Calculator();
    int result = calc.add(2, 3);
    assertEquals(5, result);
}

@Test
void test_given_divisor_zero_when_divide_then_throw_exception() {
    Calculator calc = new Calculator();
    assertThrows(ArithmeticException.class, () -> calc.divide(5, 0));
}
```

### 4.2 Casos parametrizados

Reusar pruebas para múltiples conjuntos de datos:

```java
@ParameterizedTest(name = "test_given_{0}_when_toUpperCase_then_{1}")
@CsvSource({
  "hello, HELLO",
  "world, WORLD",
  "JUnit, JUNIT"
})
void test_given_input_when_toUpperCase_then_returns_expected(String input, String expected) {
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
void test_given_an_even_number_when_isEven_then_return_expected(int number, boolean expected) {
    assertEquals(expected, MyUtils.isEven(number));
}
```

---

## 5. Asertos básicos

Los **asertos** (`asserts`) son el corazón de una prueba unitaria en JUnit.  
Su papel es **verificar que el resultado real producido por el código bajo prueba coincide con el resultado esperado**.  

### ¿Qué se pretende con los asertos?
- **válidar el comportamiento esperado**: confirmar que una función devuelve el valor correcto o lanza la excepción adecuada.  
- **Detectar errores rápidamente**: si el código cambia y rompe el contrato definido por los tests, los asertos fallarán.  
- **Documentar la intención**: cada aserto explica de manera implícita cuál es la regla de negocio que se debe cumplir.  
- **Asegurar la calidad y la regresión**: los asertos actúan como un “sistema de alarma” cuando algo que funcionaba deja de hacerlo tras un cambio.  

### Principios de uso
1. **Un test ≠ varios escenarios distintos**: cada prueba debe centrarse en **un único caso** con sus asertos correspondientes.  
2. **Claridad**: siempre que sea posible, añadir mensajes personalizados en los asertos para identificar la causa del fallo.  
3. **Atomicidad**: no encadenar demasiadas verificaciones no relacionadas en la misma prueba.  
4. **Agrupación**: cuando se necesiten varias verificaciones relacionadas, usar `assertAll` para evaluarlas juntas.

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
| `assertDoesNotThrow(executable)` | Verificar que no lance excepción. | `assertDoesNotThrow(() -> parser.parse("texto válido"));` |
| `assertAll(...)` | Agrupar varias aserciones para ejecutarlas todas y reportar todos los fallos. | `java assertAll("Persona válida",` <br> ` () -> assertEquals("Juan", p.getNombre()),` <br> ` () -> assertTrue(p.getEdad() > 0)`<br>`);` |

---

## 6. Asertos para métodos que lanzan excepciones

En muchas ocasiones, lo que queremos comprobar en una prueba no es el valor devuelto por un método, sino **que dicho método lance (o no lance) una excepción concreta**.  
Esto es especialmente útil para válidar **precondiciones** (ej. divisiones entre cero, acceso a recursos inexistentes, operaciones no permitidas).

### Singularidad de este tipo de tests
- Un método puede tener un **resultado válido** o bien **interrumpir su ejecución con una excepción**.  
- Si se espera una excepción y el método **no la lanza**, la prueba debe fallar.  
- Si **no se espera excepción** y el método la lanza, la prueba también debe fallar.  
- JUnit 5 proporciona asertos específicos (`assertThrows`, `assertDoesNotThrow`) que permiten expresar esta intención de manera clara y legible.

### El papel de las funciones *lambda*

Tanto `assertThrows` como `assertDoesNotThrow` **no reciben directamente el resultado del método bajo prueba**, sino de una **función lambda** que encapsula la ejecución del método.  
Esto es necesario porque:

1. **Se precisa diferir la ejecución**: JUnit 5 necesita “guardar” el bloque de código y decidir **cuándo y cómo ejecutarlo** dentro del assert.  
   - Si invocáramos el método directamente, la excepción saltaría *antes* de que el framework pueda comprobarla.  
2. **Por claridad y expresividad**: al envolver la llamada en una lambda (`() -> ...`), queda claro qué bloque de código se está válidando.  
3. **Por compatibilidad con interfaces funcionales**: JUnit 5 espera un `Executable` (una interfaz funcional de JUnit 5), que se implementa de forma natural con una lambda en Java 8+.  

**Ejemplo incorrecto (no usar):**

```java
// Esto compila pero no hace lo esperado: la excepción se lanza antes del assert
assertThrows(ArithmeticException.class, calc.divide(10, 0));
```

**Resolviendo el ejemplo con llamadas lambda:**

Si diferimos la llamada al método `calc.divide`dentro de una llamada *lambda* el aserto compila y se obtiene lo esperado.

```java
// La llamada está diferida dentro de la lambda
assertThrows(ArithmeticException.class, () -> calc.divide(10, 0));
```

### 6.1. Cuando se espera que se lance una excepción

Se usa `assertThrows`, indicando la clase de la excepción esperada y el bloque de código a ejecutar.

**Ejemplo 1: división por cero**

```java
@Test
void given_divisor_zero_when_divide_then_throw_arithmeticException() {
    Calculator calc = new Calculator();
    assertThrows(ArithmeticException.class, () -> calc.divide(10, 0));
}
```

**Ejemplo 2: parámetro nulo**

```java
@Test
void test_given_null_name_when_createUser_then_throw_illegalArgumentException() {
    assertThrows(IllegalArgumentException.class, () -> new User(null, "correo@test.com"));
}
```

### 6.2. Cuando no se espera ninguna excepción

Se usa `assertDoesNotThrow`, pasando el bloque de código a verificar.

**Ejemplo 1: división con números válidos**

```java
@Test
void test_given_valid_numbers_when_divide_then_not_throw_exception() {
    Calculator calc = new Calculator();
    assertDoesNotThrow(() -> calc.divide(10, 2));
}
```

**Ejemplo 2: parámetro nulo**

```java
@Test
void test_given_valid_name_when_createUser_then_not_throw_exception() {
    assertDoesNotThrow(() -> new User("Ana", "ana@test.com"));
}
```

### 6.3 Buenas prácticas

1. Nombres claros de los tests: deben indicar tanto la condición de entrada como la expectativa de excepción.
   - Ejemplo: `test_given_nullName_when_createUser_then_throwIllegalArgumentException`.

2. Una única expectativa por prueba: no mezclar casos donde se espera excepción y donde no en el mismo método de test.

3. Usar lambdas cortas: nunca llamar al método directamente en `assertThrows`, sino dentro de un () -> ....

## 7. Mensajes personalizados en los asertos

Por defecto, cuando un aserto falla, JUnit muestra un mensaje genérico indicando el valor esperado y el valor real.  
Sin embargo, muchas veces es útil **añadir un mensaje personalizado** que ayude a entender **por qué** esa comprobación es importante y en qué contexto ha fallado.

### Finalidad de la personalización
1. **Mayor claridad en los informes de fallos**: los mensajes permiten identificar rápidamente el escenario de prueba fallido.  
2. **Contexto adicional**: ayudan a distinguir entre asertos similares en un mismo test.  
3. **Mejor comunicación en equipos**: cuando varios programadores analizan los resultados, los mensajes explicativos evitan confusiones.  

### Forma de uso
Todos los métodos de aserto de JUnit aceptan, como primer argumento opcional, un **String** con el mensaje de error a mostrar si la comprobación falla.

### Ejemplos

**`assertEquals` con mensaje personalizado**

```java
@Test
void test_given_two_numbers_when_add_then_return_sum() {
    Calculator calc = new Calculator();
    int result = calc.add(2, 3);
    assertEquals(5, result, "La suma de 2 + 3 debería ser 5");
}
```

**`assertTrue` con mensaje explicativo**

```java
@Test
void test_given_new_user_when_created_then_should_be_active() {
    User u = new User("Ana", "ana@test.com");
    assertTrue(u.isActive(), "Un nuevo usuario debe crearse en estado activo");
}
```

**`assertThrows` comprobando excepción esperada**

```java
@Test
void test_given_invalid_email_when_createUser_then_throw_exception() {
    assertThrows(IllegalArgumentException.class,
        () -> new User("Ana", "correo_inválido"),
        "Debe lanzarse IllegalArgumentException si el email no es válido"
    );
}
```

**`assertAll` con contexto global y mensajes individuales**

```java
@Test
void test_given_person_when_created_then_válidate_fields() {
    Person p = new Person("Juan", 30);
    assertAll("válidar datos de la persona",
        () -> assertEquals("Juan", p.getName(), "El nombre debe ser Juan"),
        () -> assertEquals(30, p.getAge(), "La edad debe ser 30"),
        () -> assertTrue(p.isActive(), "La persona debe estar activa al crearse")
    );
}
```

---

## 8. Recursos adicionales

- Guía oficial de JUnit 5: [JUnit 5 User Guide](https://docs.junit.org/current/user-guide/)  
