# Especificación funcional

---

> **Propósito**: permitir que el programador diseñe los tests **sin leer el código**, utilizando pre/postcondiciones, entradas, salidas y reglas de negocio.

## 1. `Rating` (Value Object)
**Propósito.** Representar una valoración numérica con **1 decimal**. El constructor privado normaliza la escala; la fábrica valida y construye.

### 1.1 `private Rating(BigDecimal v)`
- **Efecto:** Guarda `v` con `scale=1` y `RoundingMode.HALF_UP`.  
- **Garantías:** Inmutabilidad del campo interno.  
- **Observación:** La normalización de escala se hace **siempre** en el constructor.

### 1.2 `static Rating of(double raw)`
- **Entrada:** `raw` (double).  
- **Salida:** `Rating` con `scale=1`.  
- **Comportamiento actual del código:**  
  - Crea un `Rating` si `raw < 0` **o** `raw <= 5.1` (condición con `||`).  
  - Lanza `IllegalArgumentException` solo si `raw > 5.1`.  
  - **Desviación conocida (bug intencionado):** Se aceptan valores **negativos** y el límite superior es **5.1** en vez de **5.0**. Los tests deben detectarlo.
- **Postcondiciones esperadas por diseño:**  
  - `asBigDecimal().scale() == 1`.  
  - (Negocio deseado) `0.0 <= asDouble() <= 5.0` y redondeo HALF_UP a 1 decimal.  

### 1.3 `BigDecimal asBigDecimal()`
- **Salida:** `BigDecimal` con **scale=1** (porque el constructor la fija).  
- **Garantía:** No expone mutabilidad.

### 1.4 `double asDouble()`
- **Salida:** `double` equivalente a `value.doubleValue()`.

### 1.5 `String toString()`
- **Salida:** Representación con un decimal (p. ej., `"4.8"`).  
- **Motivo:** Delegada en `BigDecimal#toString()` tras fijar `scale=1`.

---

## 2. `Course` (Entidad simple / `record`)
**Firma:** `public record Course(String id, String subject, Level level, Rating rating, boolean active)`  
**Campos:** `id`, `subject`, `level`, `rating`, `active`.

- **Comportamiento actual del código:** Es un **record** sin validaciones.  
- **Invariantes deseados (a comprobar con tests):**  
  - `id` y `subject` no vacíos; `rating` no nulo; `level` ∈ {`BEGINNER`,`INTERMEDIATE`,`ADVANCED`}.  
  - **Nota:** El código **no** valida estos invariantes; cualquier validación debe ser externa o de tests.

---

## 3. `Level` (enum)
**Valores:** `BEGINNER`, `INTERMEDIATE`, `ADVANCED`.  
**Override:** `toString()`.

- **salida:**   
  - El devuelve el nombre en inglés y en minúscula.  

---

## 4. `Teacher` (Entidad)
**Campos:** `id` (String), `name` (String). **Getters:** `id()`, `name()`.  
**Igualdad y hash:** override de `equals`/`hashCode`.

---

## 5. Puertos (interfaces de dominio)
### 5.1 `ICourseRepository#findBySubjectAndLevel(String subject, Level level)`
- **Salida:** `List<Course>` (posiblemente vacía, nunca nula).  
- **Expectativa de contrato:** **No** reordenar ni mezclar materias/levels; devolver tal y como la fuente lo proporcione.  
- **Uso en aplicación:** Consumido por el caso de uso para ordenar **en la capa de aplicación**.

### 5.2 `ITeacherRepository#findTopByCourseAndShiftOrderedByRatingDesc(String courseId, String shift)`
- **Salida:** `Optional<Teacher>`.  
- **Reglas de negocio esperadas:** Filtrar por curso y turno; ordenar por rating desc; en empate, `id` menor. *(No hay implementación en el código actual).*

---

## 6. Comparador de cursos por rating (Aplicación)
### 6.1 `CourseByRatingComparator implements Comparator<Course>`
- **Firma:** `int compare(Course a, Course b)`  
- **Comportamiento actual del código:** **Ordena por rating en orden ASCENDENTE** (usa `a.rating().asBigDecimal().compareTo(b.rating().asBigDecimal())`).  

---

## 7. Caso de uso y puerto inbound (Aplicación)
### 7.1 `IGetCoursesBySubjectAndLevel`
- **Firma:** `List<Course> execute(String subject, Level level)`.  
- **Rol:** Puerto de **entrada** de aplicación.

### 7.2 `GetCoursesBySubjectAndLevelUseCase implements IGetCoursesBySubjectAndLevel`
- **Dependencia:** `ICourseRepository` (débil, por interfaz).  
- **Lógica actual:**  
  1) Recupera cursos con `findBySubjectAndLevel(subject, level)`.  
  2) **Ordena** con `new CourseByRatingComparator()` y devuelve `toList()`.  

---

## 8. Adaptador inbound (presentación / orquestación)
### 8.1 `GetCoursesBySubjectAndLevelService`
- **Construcción:** Recibe un `ICourseRepository` y compone el **caso de uso** internamente (`new GetCoursesBySubjectAndLevelUseCase(repository)`).  
- **Operación:** `getCourses(subject, level)` → delega en `useCase.execute`.  
- **Acoplamiento:**  
  - Débil hacia el *puerto* (`IGetCoursesBySubjectAndLevel`).  
  - **Fuerte** hacia la implementación concreta del use case (lo instancia).  

---
