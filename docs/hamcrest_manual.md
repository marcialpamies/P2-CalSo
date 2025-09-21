# Uso de Hamcrest con JUnit 5

Hamcrest es una librería que complementa a JUnit permitiendo escribir **asserts más expresivos** y legibles.  
En lugar de comprobar condiciones con `assertTrue` o `assertEquals`, se usan **matchers** que describen lo esperado.

---

## 1. Incorporación al proyecto Maven

En el `pom.xml`, añadir la dependencia de Hamcrest (en el pom del proyecto ya viene configurado):

```xml
<dependency>
  <groupId>org.hamcrest</groupId>
  <artifactId>hamcrest</artifactId>
  <version>2.2</version>
  <scope>test</scope>
</dependency>
```
## 2. Estructura básica de un aserto Hamcrest

```java
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ClaseTest{
  ...
  @Test
  public void test_given_when_spec_then_test_behaviour(){
    ...
    assertThat(valorReal, matcher);
    ...
  }
}
```
- `valorReal`: el valor a comprobar.
- `matcher`: la condición esperada, expresada con los matchers de Hamcrest.

## 3. Ejemplos básicos de matchers
### 3.1 Igualdad

```java
assertThat(2 + 2, equalTo(4));
assertThat("Hola", is("Hola"));
```

### 3.2 Comparaciones numéricas

```java
assertThat(5, greaterThan(3));
assertThat(5, lessThanOrEqualTo(10));
```

### 3.3 Strings

```java
assertThat("JUnit 5 con Hamcrest", containsString("Hamcrest"));
assertThat("JUnit 5", startsWith("JUnit"));
assertThat("JUnit 5", endsWith("5"));
```

### 3.4 Colecciones y listas

```java
List<String> lista = List.of("A", "B", "C");

assertThat(lista, hasSize(3));
assertThat(lista, contains("A", "B", "C"));
assertThat(lista, hasItem("B"));
```

### 3.5 Combinación de matchers

```java
assertThat(7, allOf(greaterThan(5), lessThan(10)));
assertThat("Test", anyOf(startsWith("T"), endsWith("X")));
```

## 4. Ventajas respecto a asertos clásicos de JUnit

- **Legibilidad**: Los matchers se leen casi como frases en lenguaje natural.

## Ejemplo:

```java
assertThat(lista, hasItem("B"));
```

es más expresivo que

```java
assertTrue(lista.contains("B"));
```

**Mensajes de error más claros**: Al fallar, muestran qué se esperaba y qué se obtuvo.

# Comparación de asertos en JUnit clásico vs Hamcrest

A continuación se muestran ejemplos donde se comparan los asertos clásicos de JUnit con su equivalente usando Hamcrest.

---

## 1. Igualdad simple

| JUnit clásico | Hamcrest |
|---------------|----------|
| ```assertEquals(4, 2 + 2);``` | ```assertThat(2 + 2, equalTo(4));``` |

---

## 2. Condición booleana

| JUnit clásico | Hamcrest |
|---------------|----------|
| ```assertTrue(valor > 5 && valor < 10); ``` | ```assertThat(valor, allOf(greaterThan(5), lessThan(10)));``` |

---

## 3. Strings

| JUnit clásico | Hamcrest |
|---------------|----------|
| ```assertTrue(texto.contains("Hola"));``` | ```assertThat(texto, containsString("Hola")); ``` |
| ```assertTrue(texto.startsWith("JUnit")); ``` | ```assertThat(texto, startsWith("JUnit")); ``` |
| ```assertTrue(texto.endsWith("5")); ``` | ```assertThat(texto, endsWith("5")); ``` |

---

## 4. Listas y colecciones

| JUnit clásico | Hamcrest |
|---------------|----------|
| ```assertEquals(3, lista.size()); ``` | ```assertThat(lista, hasSize(3)); ``` |
| ```assertTrue(lista.contains("B")); ``` | ```assertThat(lista, hasItem("B")); ``` |
| ```assertArrayEquals(new String[]{"A","B","C"}, lista.toArray()); ``` | ```assertThat(lista, contains("A","B","C")); ``` |

---

## 5. Combinación de condiciones

| JUnit clásico | Hamcrest |
|---------------|----------|
| ```assertTrue(valor > 0 \|\| valor == -1); ``` | ```assertThat(valor, anyOf(greaterThan(0), equalTo(-1))); ``` |

---

# Matchers más utilizados en Hamcrest

A continuación se muestran los *matchers* más habituales de Hamcrest, con su explicación y un ejemplo.

---

## 1. `equalTo`
- **Descripción**: Comprueba igualdad de objetos o valores primitivos.
- **Ejemplo**:
```java
assertThat(2 + 2, equalTo(4));
assertThat("Hola", equalTo("Hola"));
```

---

## 2. `is`
- **Descripción**: Azúcar sintáctico para mejorar legibilidad. Se suele usar junto con otros matchers.
- **Ejemplo**:
```java
assertThat(5, is(equalTo(5)));
assertThat("JUnit", is("JUnit"));
```

---

## 3. `not`
- **Descripción**: Comprueba que un valor **no** cumpla la condición del matcher indicado.
- **Ejemplo**:
```java
assertThat(3, not(equalTo(5)));
assertThat("Hola", not(containsString("Adiós")));
```

---

## 4. `nullValue` y `notNullValue`
- **Descripción**: Comprueba si un valor es `null` o no.
- **Ejemplo**:
```java
assertThat(objeto, nullValue());
assertThat(objeto, notNullValue());
```

---

## 5. `greaterThan`, `greaterThanOrEqualTo`, `lessThan`, `lessThanOrEqualTo`
- **Descripción**: Comparaciones numéricas.
- **Ejemplo**:
```java
assertThat(7, greaterThan(5));
assertThat(5, greaterThanOrEqualTo(5));
assertThat(3, lessThan(10));
assertThat(4, lessThanOrEqualTo(4));
```

---

## 6. `containsString`, `startsWith`, `endsWith`
- **Descripción**: Matchers para cadenas de texto.
- **Ejemplo**:
```java
assertThat("JUnit con Hamcrest", containsString("Hamcrest"));
assertThat("JUnit 5", startsWith("JUnit"));
assertThat("JUnit 5", endsWith("5"));
```

---

## 7. `hasSize`
- **Descripción**: Comprueba el tamaño de una colección.
- **Ejemplo**:
```java
List<String> lista = List.of("A", "B", "C");
assertThat(lista, hasSize(3));
```

---

## 8. `hasItem` y `hasItems`
- **Descripción**: Comprueba que una colección contiene uno o varios elementos.
- **Ejemplo**:
```java
List<String> lista = List.of("A", "B", "C");
assertThat(lista, hasItem("B"));
assertThat(lista, hasItems("A", "C"));
```

---

## 9. `contains`
- **Descripción**: Comprueba que una colección contiene exactamente los elementos indicados y en ese orden.
- **Ejemplo**:
```java
List<String> lista = List.of("A", "B", "C");
assertThat(lista, contains("A", "B", "C"));
```

---

## 10. `allOf` y `anyOf`
- **Descripción**: Combinan varios matchers.
  - `allOf`: todos deben cumplirse (AND).
  - `anyOf`: al menos uno debe cumplirse (OR).
- **Ejemplo**:
```java
assertThat(7, allOf(greaterThan(5), lessThan(10)));
assertThat("JUnit", anyOf(startsWith("J"), endsWith("X")));
```

---

## 11. `instanceOf`
- **Descripción**: Comprueba que un objeto sea de una clase concreta.
- **Ejemplo**:
```java
assertThat("texto", instanceOf(String.class));
```

---

## 12. `sameInstance`
- **Descripción**: Comprueba que dos variables apuntan al **mismo objeto en memoria** (referencia).
- **Ejemplo**:
```java
String a = "hola";
String b = a;
assertThat(a, sameInstance(b));
```

---

# Conclusión

- Hamcrest proporciona una colección muy amplia de *matchers*.  
- Los más habituales cubren igualdad, colecciones, cadenas y combinaciones lógicas.  
- La sintaxis `assertThat(valor, matcher)` facilita expresividad y claridad en los tests.
- Con **JUnit clásico**, los asserts se basan en comparaciones y booleanos, lo que puede generar mensajes de error poco descriptivos.  
- Con **Hamcrest**, los asserts se leen como frases en lenguaje natural, y al fallar producen mensajes más claros sobre lo esperado y lo recibido.
