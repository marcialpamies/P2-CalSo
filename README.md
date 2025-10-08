# Práctica 2  
## Pruebas Unitarias con JUnit 5 

**Curso 2025/2026 – Calidad del Software**

---
# Índice

- [Objetivos](#objetivos)
- [Entorno de trabajo](#entorno-de-trabajo)
  - [Nota importante](#nota-importante)
- [Contexto](#contexto)
- [Arquitectura del ejercicio](#arquitectura-del-ejercicio)
- [Dependencias entre clases bajo prueba](#dependencias-entre-clases-bajo-prueba)
- [Previo](#previo)
- [Ejercicios propuestos](#ejercicios-propuestos)
  1. [Repositorio GitHub y ramas](#1-establecer-el-repositorio-de-versiones-en-un-repositorio-privado-de-github-del-coordinador-establecer-las-ramas-inidicadas-en-el-apartado-previo-e-invitar-al-profesor)
  2. [Casos de prueba del dominio](#2-desarrollar-los-casos-del-prueba-que-no-se-encuentren-implementados-de-las-clases-del-dominio-marcadas)
  3. [Documentación de errores en README.md (dominio)](#3-documentar-en-el-archivo-readmemd-los-errores-detectados-por-los-casos-de-prueba-implementados-en-cada-clase-de-prueba-del-paso-anterior-comentando-las-modificaciones-realizadas-en-el-código-de-cada-clase)
  4. [Implementación del Stub `CourseRepository`](#4implementar-el-stub-doble-de-la-clase-courserepository-ya-que-no-disponemos-de-la-implementación-final-del-repositorio)
  5. [Casos de prueba `CourseByRatingComparator` y `GetCoursesBySubjectAndLevelUseCase`](#5-implementar-los-casos-de-prueba-de-las-clases-coursebyratingcomparatory-getcoursesbysubjectandlevelusecaseque-se-encuentren-sin-implementar-en-su-clase-de-prueba)
  6. [Documentación de errores en README.md (aplicación)](#6-documentar-en-el-archivo-readmemd-los-errores-detectados-por-los-casos-de-prueba-implementados-en-cada-clase-de-prueba-del-paso-anterior-comentando-las-modificaciones-realizadas-en-el-código-de-cada-clase)
  7. [Unificación de ramas](#7-unificar-el-contenido-de-las-ramas-en-la-rama-main)
  8. [Cobertura de pruebas con EclEmma](#8-estudiar-la-covertura-del-conjunto-total-de-pruebas-implementadas)
- [Entregables](#entregables)
- [Evaluación](#evaluación)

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
        Teacher:::test
        Level:::test
        Rating:::test
        *ICourseRepository*
        *ITeacherRepository*
    end

    subgraph Application
        *IGetCoursesBySubjectAndLevel*
        UseCase[GetCoursesBySubjectAndLevelUseCase]:::test
        Comparator[CourseByRatingComparator]:::test
    end

    subgraph Adapters
        Inbound[GetCoursesBySubjectAndLevelService]
        Outbound[StubCourseRepository *testing*]:::impl
    end

classDef test fill:#ffcccc, stroke:#ff0000, stroke-width:2px;
classDef impl fill:#ccffcc, stroke:#00ff00, stroke-width:2px;
```
Las clases marcadas de color rojo son auqellas que son objeto de las pruebas unitarias en esta práctica y la marcada de color verde representa un clase que actúa como doble necesaria para la ejecución de pruebas unitarias.

## Dependencias entre clases bajo prueba

```mermaid
classDiagram
   class ITeacherRepository {
        <<interface>>
        +findTopByCourseAndShiftOrderedByRatingDesc(String, String): Optional < Teacher >*
    }

    class Teacher:::test {
        -String id
        -String name
        +id()
        +name()
        +equals(Object)
        +hashCode()
    }

    class Course {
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

    class ICourseRepository {
        <<interface>>
        +findBySubjectAndLevel(String, Level): List< Course >*
    }

    class IGetCoursesBySubjectAndLevel {
        <<interface>>
        +execute(String, Level): List< Course >*
    }

    class GetCoursesBySubjectAndLevelUseCase:::test {
        -ICourseRepository courseRepository
        +execute(String, Level): List< Course >
    }

    class CourseByRatingComparator:::test {
        +compare(Course, Course): int
    }

    class GetCoursesBySubjectAndLevelService {
        -IGetCoursesBySubjectAndLevel useCase
        +getCourses(String, Level): List< Course >
    }

    class StubCourseRepository:::impl{
      +findBySubjectAndLevel(String, Level): List< Course >
    }


    %% Dependencias
    ITeacherRepository --> Teacher
    ICourseRepository --> Course
    Course --> Level
    Course --> Rating
    IGetCoursesBySubjectAndLevel <|.. GetCoursesBySubjectAndLevelUseCase
    ICourseRepository <|.. StubCourseRepository
    GetCoursesBySubjectAndLevelUseCase ..> ICourseRepository
    GetCoursesBySubjectAndLevelUseCase --> CourseByRatingComparator
    GetCoursesBySubjectAndLevelService ..> IGetCoursesBySubjectAndLevel

    classDef test fill:#ffcccc, stroke:#ff0000, stroke-width:2px;
    classDef impl fill:#ccffcc, stroke:#00ff00, stroke-width:2px;

```
Las clases marcadas de color rojo son auqellas que son objeto de las pruebas unitarias en esta práctica y la marcada de color verde representa un clase que actúa como doble necesaria para la ejecución de pruebas unitarias.
Es importante observar el uso de las interfaces para aislar (abstraer) las dependencias de otras clases y favorecer el sistema de pruebas. 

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

1. [Especificación de las clases del proyecto](./docs/specification.md)
2. [Manual básico de JUnit 5](./docs/manual_JUnit5.md)
3. [Uso de Hamcrest con JUnit 5](./docs/hamcrest_manual.md)
4. [Crear y ejecutar casos de prueba](./docs/Crear_y_ejecutar_tests.md)

### IMPORTANTE:

Abordaremos las pruebas de unidad comenzando por las capas más profundas de la arquitectura (modelo) e iremos desplazando nuestro interés hacia las capas de aplicación e infraestructura. Tengase en cuenta que las pruebas se deben implementar pensando en la especificación ya que si pensamos en el código implementado podemos cometer el error de validar un código que no responde a la especificación original.

Observese que para las pruebas unitarias de `GetCoursesBySubjectAndLevelUseCase` se precisa de la clase `CourseRepository`que no se encuentra implementada (solo disponemos de su interface) por lo que se hace necesaria la implementación de un *stub* que simule la implementación de la funcionalidad mínima de dicho repositorio para poder realizar las pruebas unitarias de la clase implementada (`GetCoursesBySubjectAndLevelUseCase`).

---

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

La evaluación se realilzará de forma individual y colectiva y podrá sufrir modificaciones en función de la participación de los miembros del grupo, el reparto de las tareas de la práctica y/o la configuración del repositorio (privado, acceso profesor...)

--

**Casos de prueba de dominio (Level, Rating, Teacher) – 2.5 puntos**

2.0: Todos los tests implementados y correctos.

1.0: Tests incompletos o superficiales.

0: No realizado.

**Documentación inicial en README.md (errores detectados en dominio) – 1 punto**

1.0: README describe claramente los errores detectados y la forma en la que se han resuelto.

0.5: Documentación incompleta.

0: No realizado.

**Stub de ICourseRepository – 1.5 puntos**

1.5: Stub correcto en carpeta test, cumple contrato.

1.0: Stub implementado pero incompleto.

0: No realizado.

**Casos de prueba de CourseByRatingComparator y GetCoursesBySubjectAndLevelUseCase – 2.5 puntos**

2.0: Tests completos y funcionales.

1.0: Tests incompletos o superficiales.

0: No realizado.

**Documentación en README.md – 1 punto**

1.0: Documentación clara de los errores detectados y la forma en la que se han resuelto.

0.5: Documentación incompleta.

0: No realizado.

**Merge de ramas en main – 0.5 puntos**

0.5: Ramas unificadas con PRs correctamente.

0: No realizado.

**Cobertura de pruebas con EclEmma – 1 punto**

1.0: Informe de cobertura con reflexión.

0.5: Informe sin reflexión.

0: No realizado.                                                             |

