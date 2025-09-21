package com.formandera.pr1.domain.repositories;

import com.formandera.pr1.domain.model.Teacher;
import java.util.Optional;

public interface ITeacherRepository {
	Optional<Teacher> findTopByCourseAndShiftOrderedByRatingDesc(String courseId, String shift);
}
