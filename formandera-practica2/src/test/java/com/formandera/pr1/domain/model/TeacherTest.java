package com.formandera.pr1.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;


class TeacherTest {

	// Valorar la posibilidad de utilizar etiquetas @Before, @BeforeEach o pruebas parametrizadas
	// siempre que mantengan las pruebas independientes.
	
	// === Constructores y getters ===
	@Test
	void test_given_valid_id_and_name_when_create_teacher_then_fields_are_accessible() {
		fail("Sin implementar todavía");
	}

    @Test
    void test_given_null_id_when_create_teacher_then_throw_nullPointerException() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_given_null_name_when_create_teacher_then_throw_nullPointerException() {
        fail("Sin implementar todavía");
    }

    // === Equals básico ===
    @Test
    void test_given_same_object_when_equals_then_return_true() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_given_teacher_with_same_name_but_different_id_when_equals_then_return_true_due_to_bug() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_given_teacher_with_different_name_and_different_id_when_equals_then_return_false() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_given_teacher_and_non_teacher_when_equals_then_return_false() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_given_teacher_and_null_when_equals_then_return_false() {
        fail("Sin implementar todavía");
    }

    // === HashCode básico ===
    @Test
    void test_given_teachers_with_same_name_but_different_id_when_hashCode_then_return_equal_due_to_bug() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_given_teachers_with_different_name_when_hashCode_then_return_different() {
        fail("Sin implementar todavía");
    }

   // === Contrato equals/hashCode ===
    @Test
    void test_given_two_teachers_with_same_name_when_equals_then_they_should_be_in_same_hashSet_bucket_due_to_bug() {
        fail("Sin implementar todavía");
    }
	
    @Test
    void test_equals_should_be_reflexive() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_equals_should_be_symmetric() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_equals_should_be_transitive() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_equals_should_be_consistent() {
        fail("Sin implementar todavía");
    }
}
