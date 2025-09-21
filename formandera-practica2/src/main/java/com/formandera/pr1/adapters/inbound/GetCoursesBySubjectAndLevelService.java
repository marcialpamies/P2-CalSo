package com.formandera.pr1.adapters.inbound;

import com.formandera.pr1.application.ports.inbound.IGetCoursesBySubjectAndLevel;
import com.formandera.pr1.application.usecases.GetCoursesBySubjectAndLevelUseCase;
import com.formandera.pr1.domain.model.Course;
import com.formandera.pr1.domain.model.Level;
import com.formandera.pr1.domain.repositories.ICourseRepository;

import java.util.List;

public class GetCoursesBySubjectAndLevelService {
	
	private final IGetCoursesBySubjectAndLevel useCase;

    public GetCoursesBySubjectAndLevelService(ICourseRepository repository) {
        this.useCase = new GetCoursesBySubjectAndLevelUseCase(repository);
    }

    public List<Course> getCourses(String subject, Level level) {
        return useCase.execute(subject, level);
    }

}
