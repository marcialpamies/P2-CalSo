package com.formandera.pr1.application.usecases.resources;

import com.formandera.pr1.domain.model.Course;

import java.util.Comparator;

public class CourseByRatingComparator implements Comparator<Course>{
  
  @Override
  public int compare(Course a, Course b) {
    return a.rating().asBigDecimal().compareTo(b.rating().asBigDecimal());
  }

}
