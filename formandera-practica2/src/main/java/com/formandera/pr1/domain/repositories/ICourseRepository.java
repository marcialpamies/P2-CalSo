package com.formandera.pr1.domain.repositories;

import com.formandera.pr1.domain.model.Course;
import com.formandera.pr1.domain.model.Level;

import java.util.List;

public interface ICourseRepository {

	    List<Course> findBySubjectAndLevel(String subject, Level level);

}
