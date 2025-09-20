# Práctica 2  
## Pruebas Unitarias con JUnit 5 

**Curso 2025/2026 – Calidad del Software**

---

## Objetivos

- Definir y ejecutar **pruebas unitarias con JUnit 5** en Eclipse.  
- Emplear **stubs y mocks (Mockito)** para manejar dependencias entre clases.  
- Analizar la **cobertura de pruebas con EclEmma** en Eclipse.  
- Aplicar un enfoque de **arquitectura hexagonal** para facilitar la estructura de las pruebas.  

---

## Entorno de trabajo

- **Eclipse IDE 2025-06 (4.36.0)**  
  - Incluye soporte integrado para **JUnit 5**, **Git** y **JDK >= 17**.  
  - Incluye por defecto el plugin **EclEmma Java Code Coverage 3.1.10**.  

### Nota importante
Si se usa vuestro propio ordenador:  
- Verificar que está instalado **JDK 17 o superior**.  
- Instalar **JUnit 5** en el proyecto Maven (`pom.xml` ya preparado).  
- Si no aparece la opción *Coverage As >> JUnit Test*, instalar EclEmma desde:  
  - `Help > Eclipse Marketplace... > Buscar "EclEmma"`  

---

## Contexto

La plataforma **Formandera.com** gestiona cursos, profesores y valoraciones. Queremos validar mediante **tests unitarios** aspectos críticos del dominio:

- La creación de objetos de valor como `Rating` (0–5, con redondeo a un decimal).  
- El ordenamiento de cursos (`CourseByRatingComparator`).  
- El contrato de igualdad de los profesores (`Teacher`).  
- La consulta del profesor mejor valorado en un turno (`TeacherRepository`).  

---

## Arquitectura del ejercicio

```mermaid
flowchart TB
    subgraph Domain
        Course
        Teacher
        Level
        Rating
        ICourseRepository
        ITeacherRepository
    end

    subgraph Application
        IGetCoursesBySubjectAndLevel
        UseCase[GetCoursesBySubjectAndLevelUseCase]
        Comparator[CourseByRatingComparator]
    end

    subgraph Adapters
        Inbound[GetCoursesBySubjectAndLevelService]
        Outbound[StubCourseRepository *testing*]
    end

    %% Relaciones
```


## Dependencias entre clases bajo prueba

```mermaid
classDiagram
    class Course:::test {
        +String id
        +String subject
        +Level level
        +Rating rating
        +boolean active
    }

    class Level:::test {
        +BEGINNER
        +INTERMEDIATE
        +ADVANCED
        +toString()
    }

    class Rating:::test {
        -BigDecimal value
        +static of(double): Rating
        +asBigDecimal(): BigDecimal
        +asDouble(): double
        +toString(): String
    }

    class Teacher {
        -String id
        -String name
        +id()
        +name()
        +equals(Object)
        +hashCode()
    }


    class ICourseRepository {
        +findBySubjectAndLevel(String, Level): List<Course>
    }

    class ITeacherRepository {
        +findTopByCourseAndShiftOrderedByRatingDesc(String, String): Optional<Teacher>
    }

    class IGetCoursesBySubjectAndLevel {
        +execute(String, Level): List<Course>
    }

    class GetCoursesBySubjectAndLevelUseCase:::test {
        -ICourseRepository courseRepository
        +execute(String, Level): List<Course>
    }

    class CourseByRatingComparator:::test {
        +compare(Course, Course): int
    }

    class GetCoursesBySubjectAndLevelService {
        -IGetCoursesBySubjectAndLevel useCase
        +getCourses(String, Level): List<Course>
    }


    %% Dependencias
    Course --> Level
    Course --> Rating
    IGetCoursesBySubjectAndLevel <|-- GetCoursesBySubjectAndLevelUseCase
    ICourseRepository <|-- StubCourseRepository
    GetCoursesBySubjectAndLevelUseCase ..> ICourseRepository
    GetCoursesBySubjectAndLevelUseCase --> CourseByRatingComparator
    GetCoursesBySubjectAndLevelService ..> IGetCoursesBySubjectAndLevel

    classDef test fill:#ffcccc, stroke:#ff0000, stroke-width:2px;

```

---

## Previo
- Crear un respositorio privado de **GitHub** con el nombre CalSo-25-26-P2
- Crear un **README.md** que indique el **nombre, apellidos y correo um** de los miembros del proyecto.
- Crear una rama para cada uno de los miembros identificada por siguiente secuencia: *inicialesNombreApellidos_P2*. De este modo se tendrán tres ramas (main, ABC_P2 y DEF_P2). Cada miembro trabajará en su rama y antes de la entrega se realizará un Pull Request (PR) desde sub rama personal a la rama main.
  
  ```mermaid
  flowchart TB
    subgraph Local_Workspaces
        A1[Miembro 1<br>Commit tras cada test incorporado] --> A2[Push a rama member1]
        B1[Miembro 2<br>Commit tras cada test incorporado] --> B2[Push a rama member2]
    end

    subgraph Remote_Repository[GitHub Repository]
        M[main]
        R1[branch: member1]
        R2[branch: member2]
    end

    A2 --> R1
    B2 --> R2

    R1 -->|Pull Request + Review| M
    R2 -->|Pull Request + Review| M

  ``` 
- **JUnit 5**: el proyecto Maven ya incluye la dependencia.  
- **EclEmma**: ejecuta con *Coverage As >> JUnit Test* para ver las líneas cubiertas en verde/rojo.  

---

## Ejercicios Propuestos

Para la realización de los ejercicios (proponer casos de prueba JUnit5) tendremos que tener en cuenta la especificación de nuestro conjunto de clases y el manual de uso básico de JUnit 5. Podéis ver la información en los siguientes ficheros:

[Especificación de las clases](./docs/specification.md)

[Manual básico de JUnit 5](./docs/manual_JUnit5.md)

### 1. `RatingTest`
- Verificar límites:  
  - `0` y `5.0` son válidos.  
  - `-0.1` y `5.1` deben lanzar excepción.  
- Verificar redondeo a un decimal (`4.76` → `4.8`).  

---

### 2. `CourseByRatingComparatorTest`
- Crear lista de cursos con distintos ratings.  
- Orden esperado: descendente (`5.0`, `4.7`, `4.1`).  
- Test de empate: si dos cursos tienen el mismo rating, se ordenan por `id`.  

---

### 3. `TeacherEqualsContractTest`
- Dos profesores con mismo `id` son iguales, aunque tengan distinto nombre.  
- Profesores con distinto `id` son diferentes.  
- Comprobar propiedades: reflexiva, simétrica, transitiva.  

---

### 4. `TeacherRepositoryTest`
- Usar el adapter `InMemoryRepositories`.  
- Verificar que devuelve el profesor con mejor valoración en un turno.  

---

## Ejercicios adicionales

1. Implementar un **stub** de `CourseRepository` que devuelva cursos predefinidos y comprobar que el comparador selecciona correctamente el top.  
2. Añadir un **mock** de `TeacherRepository` con Mockito y verificar interacciones (`verify`).  
3. Crear un **test de regresión** para documentar el bug de `Rating.of(5.1)` y luego corregirlo.  

---

## Entregables

- Proyecto Maven comprimido (`formandera-practica1.zip`).  
- Informe breve (máx. 1 pág.):  
  - Errores detectados.  
  - Casos de prueba diseñados.  
  - Cobertura obtenida con EclEmma/JaCoCo.  

**Fecha de entrega:** _(según indicación del docente)_
