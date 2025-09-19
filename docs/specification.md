# Especificación funcional

---

> **Propósito**: permitir que el programador diseñe los tests **sin leer el código**, utilizando pre/postcondiciones, entradas, salidas y reglas de negocio.

## 1. Clase `Rating` (Value Object)

### 1.1. `Rating(BigDecimal v)` *(constructor privado, uso interno de `of`)*  
- **Descripción**: Inicializa un objeto `Rating` con un valor decimal normalizado.  
- **Parámetros**:  
  - `v`: valor decimal ya validado y redondeado a un decimal.  
- **Postcondiciones**:  
  - Se crea un objeto inmutable de `Rating`.  
  - El acceso debe realizarse siempre a través de `Rating.of(double raw)`.

### 1.2. `static Rating of(double raw)`
- **Descripción**: Crea un rating válido en el rango `[0.0, 5.0]` con redondeo a **1 decimal** (HALF_UP).  
- **Parámetros**:  
  - `raw`: valor real a normalizar.  
- **Salida**:  
  - Instancia inmutable de `Rating`.  
- **Precondiciones**:  
  - `raw` debe cumplir `0.0 <= raw <= 5.0`.  
- **Postcondiciones**:  
  - `asBigDecimal().scale() == 1`.  
  - `0.0 <= asDouble() <= 5.0`.  
  - `toString()` devuelve representación con 1 decimal (`"4.8"`).  
- **Errores esperados**:  
  - Si `raw < 0.0` o `raw > 5.0` ⇒ `IllegalArgumentException`.  

### 1.3. `BigDecimal asBigDecimal()`
- **Salida**: `BigDecimal` con escala 1 (HALF_UP).  
- **Garantías**: inmutable, entre `0.0` y `5.0`.

### 1.4. `double asDouble()`
- **Salida**: `double` equivalente a `asBigDecimal()`.

### 1.5. `String toString()`
- **Salida**: representación decimal con un dígito de precisión (p.ej., `"4.8"`).

---

## 2. Clase `Course` (Entidad simple / record)
- **Campos**:  
  - `id` (no nulo, no vacío): identificador único.  
  - `subject` (no nulo, no vacío).  
  - `level` ∈ `{BEGINNER, INTERMEDIATE, ADVANCED}`.  
  - `rating` ∈ `Rating` (no nulo).  
  - `active` ∈ `boolean`.  
- **Invariantes**:  
  - `rating` siempre en `[0.0, 5.0]`.  
  - `id` y `subject` no vacíos.  

### 2.1 `Course(String id, String subject, Level level, Rating rating, boolean active)`
- **Descripción**: Crea una entidad curso con identificador, materia, nivel, rating y estado.  
- **Parámetros**:  
  - `id`: identificador único del curso (no nulo, no vacío).  
  - `subject`: nombre de la materia asociada (no nulo, no vacío).  
  - `level`: nivel del curso (`BEGINNER`, `INTERMEDIATE`, `ADVANCED`).  
  - `rating`: valoración inicial (objeto `Rating`, no nulo).  
  - `active`: indica si el curso está activo.  
- **Postcondiciones**:  
  - Los campos quedan inicializados con los valores recibidos.  
  - Se cumple el invariante: `rating` en rango `[0.0, 5.0]`. 

*(No hay métodos con lógica; se usa para ordenar y transportar datos.)*

---

## 3. Clase `Teacher` (Entidad)

### 3.1 `Teacher(String id, String name)`
- **Descripción**: Crea una entidad profesor con identificador y nombre.  
- **Parámetros**:  
  - `id`: identificador único del profesor (no nulo, no vacío).  
  - `name`: nombre del profesor (no nulo, no vacío).  
- **Postcondiciones**:  
  - Los campos `id` y `name` quedan inicializados con los valores recibidos.  
  - El profesor es identificado de manera única por su `id`. 

### 3.2. `String id()` / `String name()`
- **Salida**: getters inmutables.  
- **Invariantes**:  
  - `id` no nulo y no vacío.  
  - `name` no nulo y no vacío.

### 3.3. `boolean equals(Object o)` y `int hashCode()`
- **Contrato esperado** (**identidad por `id`**):  
  - Dos `Teacher` son **iguales** si y solo si tienen el **mismo `id`**.  
  - **Independiente** del `name`.  
- **Propiedades**: reflexiva, simétrica, transitiva, consistente.  
- **Uso típico**: sets, map keys.  

---

## 4. `CourseByRatingComparator` (Aplicación)

### 4.1. `int compare(Course a, Course b)`
- **Descripción**: Orden total por **rating descendente**.  
- **Parámetros**: `a`, `b` no nulos.  
- **Salida**:  
  - `< 0` si `a` debe ir **antes** que `b`.  
  - `> 0` si `b` debe ir antes que `a`.  
  - `0` si empatan.  
- **Reglas**:  
  1. **Primario**: `rating` **desc** (5.0 antes que 4.7).  
  2. **Desempate recomendado (estable)**: `id` ascendente (`C1` < `C2`).  
- **Casos límite**:  
  - Ratings iguales; listas ya ordenadas/invertidas; `active` no afecta al orden (no filtra).  
- **Errores esperados a detectar por tests**:  
  - Implementación accidental **ascendente**; olvido de desempate estable.

---

## 5. Puertos (Interfaces)

> Los puertos son **contratos**. Para tests unitarios del dominio, usar **stubs**.

### 5.1. `CourseRepository#findBySubjectAndLevel(String subject, Level level)`
- **Descripción**: Obtiene la lista de cursos **sin alterar el orden** de origen.  
- **Parámetros**:  
  - `subject`: materia exacta (no nulo/ vacío).  
  - `level`: nivel (no nulo).  
- **Salida**:  
  - `List<Course>` (posiblemente vacía, **nunca nula**).  
- **Reglas**:  
  - No filtra por `active` salvo que la implementación lo documente explícitamente.  
- **Errores esperados a detectar por tests**:  
  - Devolver `null`; mezclar materias/ niveles; reordenar sin motivo.

### 5.2. `TeacherRepository#findTopByCourseAndShiftOrderedByRatingDesc(String courseId, String shift)`
- **Descripción**: Retorna el **mejor profesor disponible** para un curso y turno, por **rating desc**.  
- **Parámetros**:  
  - `courseId`: id del curso (no nulo/ vacío).  
  - `shift`: `"MANIANA"` o `"TARDE"` (estándar del sistema).  
- **Salida**:  
  - `Optional<Teacher>`: vacío si no hay profesores para ese curso/turno.  
- **Reglas**:  
  - En empates por rating, se selecciona el de `id` menor (orden estable).  
  - No asigna ni reserva; **solo consulta**.  
- **Errores esperados a detectar por tests**:  
  - Ignorar el turno, seleccionar mal el orden (asc en vez de desc), devolver profesores de otro curso.
