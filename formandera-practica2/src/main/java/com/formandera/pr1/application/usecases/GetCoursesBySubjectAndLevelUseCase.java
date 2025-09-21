package com.formandera.pr1.application.usecases;

import java.util.List;

import com.formandera.pr1.application.ports.inbound.IGetCoursesBySubjectAndLevel;
import com.formandera.pr1.application.usecases.resources.CourseByRatingComparator;
import com.formandera.pr1.domain.model.Course;
import com.formandera.pr1.domain.model.Level;
import com.formandera.pr1.domain.repositories.ICourseRepository;

import java.util.Comparator;
import java.util.List;

public class GetCoursesBySubjectAndLevelUseCase implements IGetCoursesBySubjectAndLevel {
	
	private final ICourseRepository courseRepository;
	
	public GetCoursesBySubjectAndLevelUseCase(ICourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

	@Override
    public List<Course> execute(String subject, Level level) {
        return courseRepository.findBySubjectAndLevel(subject, level).stream()
                .sorted(new CourseByRatingComparator())
                .toList();
    }

}
