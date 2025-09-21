package com.formandera.pr1.application.ports.inbound;

import com.formandera.pr1.domain.model.Course;
import com.formandera.pr1.domain.model.Level;

import java.util.List;

public interface IGetCoursesBySubjectAndLevel {
    List<Course> execute(String subject, Level level);
}
