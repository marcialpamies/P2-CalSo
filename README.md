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

### 1. Establecer el repositorio de versiones en un repositorio privado de GitHub del coordinador, establecer las ramas inidicadas en el apartado "Previo" e invitar al profesor.
### 2. Desarrollar los casos del prueba que no se encuentren implementados de las clases del dominio marcadas.
Se ha de dividir el trabajo entre los dos miembros del grupo de forma balanceada y seguir la dinámica de trabajo descrita en el apartado **"Previo"**. Se recuerda que cada miembro del grupo debe trabajar en su rama y hacer un commit después de la implementación de cada test.
### 3. Documentar en el archivo README.md los errores detectados por los casos de prueba implementados en cada clase de prueba del paso anterior, comentando las modificaciones realizadas en el código de cada clase.
Cada miembro trabajará en su rama con su propia versión del README.md (que será la misma para ambos inicialmente). Este apartado se puede realizar incorporando capturas, documentando textualmente o mediante una combinación de ambas.
### 4.Implementar el stub (doble) de la clase `CourseRepository` ya que no disponemos de la implementación final del repositorio.
El única función de este stub es la de servir de apoyo para realizar las pruebas de la clase `GetCoursesBySubjectAndLevelUseCase`, su implementación se desarrolla en su paquete asociado, según la arquitectura seleccionada, pero en la carpeta de test. De este modo mantendremos separados las clases de fuentes de aquelas que sólo tienen una función de prueba. Se hace contar que ese stub debe implementar el contrato establecido en la interface `ICourseRepository`y debe ser una simplificación de carácter artificia de dicho funcionamiento (no una implementación exacta). 
Este apartado se debe realizar conjuntamente por ambos miembros pero cada uno de eloos realizará sus commits y push request a sus respectivas ramas.
### 5. Implementar los casos de prueba de las clases `CourseByRatingComparator`y `GetCoursesBySubjectAndLevelUseCase`que se encuentren sin implementar en su clase de prueba.
Los miembros del grupo realizarán la implentación de los casos de prueba de forma equiibrada y realizarán los commits y push a sus respectivas ramas.
### 6. Documentar en el archivo README.md los errores detectados por los casos de prueba implementados en cada clase de prueba del paso anterior, comentando las modificaciones realizadas en el código de cada clase.
Cada miembro trabajará en su rama con su propia versión del README.md (que será la misma para ambos inicialmente). Este apartado se puede realizar incorporando capturas, documentando textualmente o mediante una combinación de ambas.
### 7 Unificar el contenido de las ramas en la rama main.
### 8. Estudiar la covertura del conjunto total de pruebas implementadas
Documentar en el README.md de la rama main la cobertura objetida por el plugin **EclEmma Java Code Coverage 3.1.10** con el total de las pruebas desarrolladas. Realizar una reflexión de cómo se podría mejorar la covertura, si fuera necesario.

---

## Entregables

- En el entregable de la tarea asociada a esta práctica en el aula virtual se indicará el enlace al repositorio de **GitHub** que contendrá: en la rama main el proyecto completo y la documentación en el README.md solicitada y, en las ramas personales la información sobre los commits/PR realizados por cada participante.

**Fecha de entrega:** 10/11/2025

---

## Evaluación

| Tarea                                                                                       | Descripción                                                                                                                                                    | Puntos         | Criterios de logro                                                                                                                                                                                          |
| ------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **1. Configuración del repositorio (GitHub privado, ramas, invitación)**                    | Repositorio privado creado, ramas `main`, `member1`, `member2` establecidas, profesor invitado como colaborador.                                               | **1 punto**    | 1.0 = Todo correctamente configurado y accesible. <br> 0.5 = Repositorio creado pero falta alguna rama o la invitación. <br> 0 = No realizado.                                                              |
| **2. Casos de prueba del dominio (Level, Rating, Teacher)**                                 | Implementación de todos los casos de prueba pendientes en clases de dominio. Trabajo dividido entre los miembros y commits tras cada test.                     | **2 puntos**   | 2.0 = Todos los tests implementados, commits granulares y balanceados. <br> 1.0 = Tests incompletos o mal repartidos. <br> 0.5 = Tests superficiales o commits poco frecuentes. <br> 0 = No realizado.      |
| **3. Documentación inicial en README.md (errores detectados en dominio)**                   | README.md con errores detectados por los tests de dominio, documentación textual o con capturas. Cada miembro trabaja en su rama.                              | **1 punto**    | 1.0 = README detallado con errores identificados y ejemplos claros. <br> 0.5 = Documentación incompleta o poco clara. <br> 0 = No realizado.                                                                |
| **4. Stub de `ICourseRepository`**                                                          | Implementación del `StubCourseRepository` en `src/test/java/...adapters/outbound`. Debe cumplir el contrato de la interfaz y permitir pruebas del caso de uso. | **1.5 puntos** | 1.5 = Stub correcto, separado en `test`, cumple el contrato y apoya los tests. <br> 1.0 = Stub implementado pero sin cubrir bien el contrato. <br> 0.5 = Stub parcial o mal ubicado. <br> 0 = No realizado. |
| **5. Casos de prueba de `CourseByRatingComparator` y `GetCoursesBySubjectAndLevelUseCase`** | Implementación equilibrada de tests que detecten los errores intencionados (ascendente/descendente). Commits frecuentes.                                       | **2 puntos**   | 2.0 = Tests completos, balanceados y con commits por test. <br> 1.0 = Tests incompletos o repartidos de forma desigual. <br> 0.5 = Tests superficiales. <br> 0 = No realizado.                              |
| **6. Documentación en README.md (errores detectados en comparator y use case)**             | Documentar en cada rama los errores detectados, capturas de ejecución de tests, comentarios de código.                                                         | **1 punto**    | 1.0 = Documentación clara, con ejemplos y/o capturas. <br> 0.5 = Documentación incompleta o superficial. <br> 0 = No realizado.                                                                             |
| **7. Merge de ramas a `main` (Pull Requests)**                                              | Integración final de ramas en `main` mediante PRs. Resolución de conflictos si existen.                                                                        | **0.5 puntos** | 0.5 = PRs creados y merges exitosos. <br> 0.25 = Integración parcial. <br> 0 = No realizado.                                                                                                                |
| **8. Cobertura de pruebas (EclEmma)**                                                       | Ejecución de cobertura total. Informe y reflexión añadidos en README.md de `main`.                                                                             | **1 punto**    | 1.0 = Informe incluido con reflexión crítica sobre cobertura. <br> 0.5 = Informe básico sin reflexión. <br> 0 = No realizado.                                                                               |

