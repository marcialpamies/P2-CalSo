package com.formandera.pr1.application.usecases;

import com.formandera.pr1.adapters.outbound.StubCourseRepository;
import com.formandera.pr1.domain.model.Level;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.List;

class GetCoursesBySubjectAndLevelUseCaseTest {

	@Test
    void test_given_courses_with_different_ratings_when_execute_then_return_desc_order_expected() {
        // Usamos el stub ya implementado
        StubCourseRepository stubRepo = new StubCourseRepository();
        GetCoursesBySubjectAndLevelUseCase useCase = new GetCoursesBySubjectAndLevelUseCase(stubRepo);

        // Ejecutar caso de uso
        List<String> result = useCase.execute("Informatica", Level.BEGINNER)
                                     .stream()
                                     .map(c -> c.id())
                                     .toList();

        // Verificar orden esperado: C2 (4.9), C1 (4.7), C3 (4.1)
        assertEquals(List.of("C2", "C1", "C3"), result,
                "Los cursos deberían ordenarse de mayor a menor rating");
    }
	
	@Test
    void test_given_courses_with_same_rating_when_execute_then_keep_original_order() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_given_empty_repository_when_execute_then_return_empty_list() {
        fail("Sin implementar todavía");
    }

    @Test
    void given_single_course_when_execute_then_return_same_course() {
        fail("Sin implementar todavía");
    }

}
