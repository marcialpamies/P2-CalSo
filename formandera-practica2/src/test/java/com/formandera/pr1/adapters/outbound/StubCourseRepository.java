package com.formandera.pr1.adapters.outbound;

import java.util.List;

import com.formandera.pr1.domain.model.Course;
import com.formandera.pr1.domain.model.Level;
import com.formandera.pr1.domain.repositories.ICourseRepository;

public class StubCourseRepository implements ICourseRepository {

	@Override
	public List<Course> findBySubjectAndLevel(String subject, Level level) {
		// Completa el método del stub con el código más simple que permita simular el comportamiento del repositorio.
		return null;
	}

}
