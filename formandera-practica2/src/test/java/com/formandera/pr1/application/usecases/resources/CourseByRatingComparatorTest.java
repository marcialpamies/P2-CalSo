package com.formandera.pr1.application.usecases.resources;


import static org.junit.jupiter.api.Assertions.*;

import com.formandera.pr1.domain.model.Course;
import com.formandera.pr1.domain.model.Level;
import com.formandera.pr1.domain.valueobjects.Rating;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class CourseByRatingComparatorTest {

	@Test
    void test_given_courses_with_different_ratings_when_sorted_then_highest_rating_first() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_given_courses_with_same_rating_when_sorted_then_keep_order_by_id_or_insertion() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_given_empty_list_when_sorted_then_return_empty_list() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_given_single_course_when_sorted_then_return_same_course() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_comparator_should_return_negative_if_first_course_has_higher_rating() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_comparator_should_return_positive_if_first_course_has_lower_rating() {
        fail("Sin implementar todavía");
    }

    @Test
    void test_comparator_should_return_zero_if_courses_have_same_rating() {
        fail("Sin implementar todavía");
    }

}
